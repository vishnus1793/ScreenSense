package com.screensense.export

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.util.zip.ZipFile

/** Returns null when the file looks valid, otherwise a short reason. Runs on every generated file. */
object Validator {
    fun validate(f: ExportFormat, file: File): String? {
        if (!file.exists() || file.length() == 0L) return "File is empty"
        return try {
            when (f) {
                ExportFormat.PDF -> file.inputStream().use { val b = ByteArray(5); it.read(b); if (String(b, Charsets.US_ASCII) != "%PDF-") "Not a valid PDF" else null }
                ExportFormat.XLSX -> ZipFile(file).use { z -> if (z.getEntry("xl/workbook.xml") == null || z.getEntry("[Content_Types].xml") == null) "Workbook structure missing" else null }
                ExportFormat.JSON -> { val e = Json.parseToJsonElement(file.readText()); if (e !is JsonObject || "application" !in e) "JSON is missing required keys" else null }
                ExportFormat.CSV -> file.bufferedReader().use { r -> if (r.readLine()?.removePrefix("\uFEFF").isNullOrBlank()) "CSV has no header" else null }
                ExportFormat.HTML -> if (!file.readText().trimEnd().endsWith("</html>")) "HTML is incomplete" else null
                ExportFormat.ZIP -> ZipFile(file).use { if (it.size() == 0) "ZIP is empty" else null }
                ExportFormat.MARKDOWN, ExportFormat.TXT -> null
            }
        } catch (e: Exception) { "Validation failed: ${e.message}" }
    }
}
