package com.screensense.data.export

import android.content.Context
import com.screensense.data.local.dao.ExportRecordDao
import com.screensense.data.local.entity.ExportRecordEntity
import com.screensense.export.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.OutputStream
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportManager @Inject constructor(
    @ApplicationContext private val ctx: Context, private val loader: ReportLoader, private val records: ExportRecordDao,
) {
    private val dir get() = File(ctx.filesDir, "exports").apply { mkdirs() }
    private val cfgJson = Json { encodeDefaults = true }

    suspend fun preview(config: ExportConfig): String = withContext(Dispatchers.IO) {
        val text = TextWriter.render(ReportBlocks.build(loader.load(config), config))
        if (text.length > 8000) text.take(8000) + "\n..." else text
    }

    suspend fun generate(config: ExportConfig, onProgress: (Float, String) -> Unit): List<ExportResult> = withContext(Dispatchers.IO) {
        onProgress(0.05f, "Reading usage data")
        val data = loader.load(config)
        val doc = ReportBlocks.build(data, config)
        val tag = FileNames.tag(config, data.range, LocalDate.now(data.zone))
        val results = mutableListOf<ExportResult>()
        val formats = config.formats.filter { it != ExportFormat.ZIP }.sortedBy { it.ordinal }
        formats.forEachIndexed { i, f ->
            onProgress(0.1f + 0.75f * i / formats.size, "Creating ${f.label}")
            results += try { create(f, data, doc, config, tag) }
            catch (e: Throwable) { listOf(ExportResult("${f.label} export", f, 0, "", false, e.message ?: e.javaClass.simpleName)) }
        }
        if (config.bundleZip && results.any { it.ok }) {
            onProgress(0.9f, "Creating ZIP")
            results += try { zip(results.filter { it.ok }, tag) } catch (e: Throwable) { ExportResult("ZIP bundle", ExportFormat.ZIP, 0, "", false, e.message) }
        }
        onProgress(0.97f, "Saving history")
        for (r in results) {
            val cfg = config.copy(period = ExportPeriodType.CUSTOM, customStart = data.range.start.toString(), customEnd = data.range.end.toString(), formats = setOf(r.format).let { if (r.format == ExportFormat.ZIP) config.formats else it }, bundleZip = r.format == ExportFormat.ZIP)
            records.insert(ExportRecordEntity(fileName = r.fileName, format = r.format.name, createdAt = System.currentTimeMillis(),
                periodStart = data.range.start.toString(), periodEnd = data.range.end.toString(), sizeBytes = r.sizeBytes,
                status = if (r.ok) "SUCCESS" else "FAILED", filePath = r.path, configJson = cfgJson.encodeToString(cfg)))
        }
        onProgress(1f, "Done")
        results
    }

    private fun create(f: ExportFormat, d: ReportData, doc: ReportDoc, c: ExportConfig, tag: String): List<ExportResult> {
        val specs: List<Pair<String, (OutputStream) -> Unit>> = when (f) {
            ExportFormat.PDF -> listOf("ScreenSense_Report_$tag.pdf" to { o: OutputStream -> PdfWriter.write(doc, o) })
            ExportFormat.XLSX -> listOf("ScreenSense_Analytics_$tag.xlsx" to { o: OutputStream -> XlsxWriter.write(ReportTables.workbook(d, c), o) })
            ExportFormat.CSV -> ReportTables.csvSet(d, c).map { (stem, t) -> "ScreenSense_${stem}_$tag.csv" to { o: OutputStream -> CsvWriter.write(t, o) } }
            ExportFormat.JSON -> listOf("ScreenSense_Data_$tag.json" to { o: OutputStream -> JsonWriter.write(d, c, o) })
            ExportFormat.HTML -> listOf("ScreenSense_Report_$tag.html" to { o: OutputStream -> o.write(HtmlWriter.render(doc).toByteArray(Charsets.UTF_8)) })
            ExportFormat.MARKDOWN -> listOf("ScreenSense_Report_$tag.md" to { o: OutputStream -> o.write(MarkdownWriter.render(doc).toByteArray(Charsets.UTF_8)) })
            ExportFormat.TXT -> listOf("ScreenSense_Report_$tag.txt" to { o: OutputStream -> o.write(TextWriter.render(doc).toByteArray(Charsets.UTF_8)) })
            ExportFormat.ZIP -> emptyList()
        }
        return specs.map { (name, write) ->
            val file = File(dir, FileNames.unique(name) { File(dir, it).exists() })
            try {
                file.outputStream().buffered().use { write(it) }
                val problem = Validator.validate(f, file)
                if (problem != null) { file.delete(); ExportResult(file.name, f, 0, "", false, problem) }
                else ExportResult(file.name, f, file.length(), file.absolutePath, true)
            } catch (e: Throwable) { file.delete(); ExportResult(file.name, f, 0, "", false, e.message ?: "Write failed") }
        }
    }

    private fun zip(ok: List<ExportResult>, tag: String): ExportResult {
        val file = File(dir, FileNames.unique("ScreenSense_Export_$tag.zip") { File(dir, it).exists() })
        ZipOutputStream(file.outputStream().buffered()).use { z ->
            ok.forEach { r -> z.putNextEntry(ZipEntry(r.fileName)); File(r.path).inputStream().use { it.copyTo(z) }; z.closeEntry() }
        }
        val problem = Validator.validate(ExportFormat.ZIP, file)
        return if (problem != null) { file.delete(); ExportResult(file.name, ExportFormat.ZIP, 0, "", false, problem) }
        else ExportResult(file.name, ExportFormat.ZIP, file.length(), file.absolutePath, true)
    }

    enum class DeleteOutcome { FILE_DELETED, FILE_ALREADY_GONE, FILE_NOT_DELETED }
    /** Removes the history entry and our private copy. Copies the user saved elsewhere are never touched. */
    suspend fun deleteRecord(r: ExportRecordEntity): DeleteOutcome = withContext(Dispatchers.IO) {
        val f = File(r.filePath)
        val outcome = when { r.filePath.isEmpty() || !f.exists() -> DeleteOutcome.FILE_ALREADY_GONE; f.delete() -> DeleteOutcome.FILE_DELETED; else -> DeleteOutcome.FILE_NOT_DELETED }
        records.delete(r.id); outcome
    }

    fun decodeConfig(json: String): ExportConfig = cfgJson.decodeFromString(json)
}
