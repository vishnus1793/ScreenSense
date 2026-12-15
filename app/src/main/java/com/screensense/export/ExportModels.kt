package com.screensense.export

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Serializable
enum class ExportFormat(val label: String, val ext: String, val mime: String) {
    PDF("PDF", "pdf", "application/pdf"),
    XLSX("Excel", "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    CSV("CSV", "csv", "text/csv"),
    JSON("JSON", "json", "application/json"),
    HTML("HTML", "html", "text/html"),
    MARKDOWN("Markdown", "md", "text/markdown"),
    TXT("Text", "txt", "text/plain"),
    ZIP("ZIP", "zip", "application/zip");   // only produced by the "bundle as ZIP" option
    companion object { val selectable = entries.filter { it != ZIP } }
}

@Serializable
enum class ExportPeriodType(val label: String) {
    TODAY("Today"), YESTERDAY("Yesterday"), LAST_7("Last 7 days"), LAST_30("Last 30 days"),
    THIS_MONTH("This month"), PREVIOUS_MONTH("Previous month"), CUSTOM("Custom range"), ALL("All history")
}

@Serializable
enum class ExportSection(val label: String) {
    COMPLETE("Complete report"), SUMMARY("Dashboard summary"), APPS("Application analytics"),
    DAILY("Daily usage"), HOURLY("Hourly statistics"), SESSIONS("Usage sessions"),
    PRODUCTIVITY("Productivity analysis"), INSIGHTS("Insights"), HISTORY("Historical data")
}

@Serializable
data class ExportConfig(
    val period: ExportPeriodType = ExportPeriodType.LAST_7,
    val customStart: String? = null,
    val customEnd: String? = null,
    val formats: Set<ExportFormat> = setOf(ExportFormat.PDF),
    val sections: Set<ExportSection> = setOf(ExportSection.COMPLETE),
    val includeCharts: Boolean = true,
    val includeCategories: Boolean = true,
    val includeComparison: Boolean = true,
    val includeRecommendations: Boolean = true,
    val includeRawData: Boolean = false,
    val includeMetadata: Boolean = true,
    val bundleZip: Boolean = false,
) {
    fun has(s: ExportSection) = ExportSection.COMPLETE in sections || s in sections
    /** Raw sessions only go into CSV / JSON / XLSX, never into the printable documents. */
    fun hasSessions() = ExportSection.SESSIONS in sections || (ExportSection.COMPLETE in sections && includeRawData)
}

data class DateRange(val start: LocalDate, val end: LocalDate) {
    val days: Long get() = ChronoUnit.DAYS.between(start, end) + 1
    fun previous(): DateRange = DateRange(start.minusDays(days), start.minusDays(1))
}

object Periods {
    fun resolve(type: ExportPeriodType, today: LocalDate, customStart: String?, customEnd: String?, firstData: LocalDate?): DateRange =
        when (type) {
            ExportPeriodType.TODAY -> DateRange(today, today)
            ExportPeriodType.YESTERDAY -> today.minusDays(1).let { DateRange(it, it) }
            ExportPeriodType.LAST_7 -> DateRange(today.minusDays(6), today)
            ExportPeriodType.LAST_30 -> DateRange(today.minusDays(29), today)
            ExportPeriodType.THIS_MONTH -> DateRange(today.withDayOfMonth(1), today)
            ExportPeriodType.PREVIOUS_MONTH -> today.minusMonths(1).let { DateRange(it.withDayOfMonth(1), it.withDayOfMonth(it.lengthOfMonth())) }
            ExportPeriodType.CUSTOM -> {
                val s = customStart?.let(LocalDate::parse) ?: today.minusDays(6)
                val e = customEnd?.let(LocalDate::parse) ?: today
                if (s <= e) DateRange(s, e) else DateRange(e, s)
            }
            ExportPeriodType.ALL -> DateRange(minOf(firstData ?: today, today), today)
        }

    /** Comparison period only makes sense for bounded periods. */
    fun previousOf(type: ExportPeriodType, range: DateRange): DateRange? = if (type == ExportPeriodType.ALL) null else range.previous()
}

data class ExportResult(
    val fileName: String, val format: ExportFormat, val sizeBytes: Long, val path: String,
    val ok: Boolean, val error: String? = null,
)

object FileNames {
    fun tag(config: ExportConfig, range: DateRange, today: LocalDate): String =
        if (config.period == ExportPeriodType.CUSTOM) "${range.start}_to_${range.end}" else today.toString()

    /** Never overwrite: add _2, _3 ... until the name is free. */
    fun unique(name: String, exists: (String) -> Boolean): String {
        if (!exists(name)) return name
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 2
        while (exists("${base}_$i$ext")) i++
        return "${base}_$i$ext"
    }
}
