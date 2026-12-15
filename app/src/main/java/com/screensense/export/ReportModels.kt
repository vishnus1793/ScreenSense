package com.screensense.export

import com.screensense.domain.AppCategory
import com.screensense.domain.ProductivityType
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class AppStat(
    val pkg: String, val name: String, val category: AppCategory, val productivity: ProductivityType,
    val totalMs: Long, val launches: Int, val share: Double, val avgSessionMs: Long,
    val firstUsed: Long, val lastUsed: Long, val daysUsed: Int,
)
data class DayStat(val date: LocalDate, val totalMs: Long, val productiveMs: Long, val entertainmentMs: Long, val launches: Int, val sessions: Int)
data class SessionRow(val pkg: String, val appName: String, val start: Long, val end: Long, val estimated: Boolean) { val durationMs get() = end - start }
data class HourStat(val hour: Int, val totalMs: Long)
data class PeriodStat(val label: String, val daysWithData: Int, val totalMs: Long, val avgDailyMs: Long, val launches: Int)
data class CategoryStat(val category: AppCategory, val totalMs: Long, val share: Double)
data class ProductivityStat(val productiveMs: Long, val neutralMs: Long, val distractingMs: Long)
data class Insight(val title: String, val description: String, val category: String, val priority: Int)
data class Totals(
    val totalMs: Long, val productiveMs: Long, val distractingMs: Long, val entertainmentMs: Long,
    val launches: Int, val sessions: Int, val daysWithData: Int,
) { val avgDailyMs: Long get() = if (daysWithData > 0) totalMs / daysWithData else 0L }

data class ReportData(
    val range: DateRange, val previousRange: DateRange?, val generatedAt: Instant, val zone: ZoneId, val appVersion: String,
    val totals: Totals, val previous: Totals?,
    val apps: List<AppStat>, val categories: List<CategoryStat>, val daily: List<DayStat>, val sessions: List<SessionRow>,
    val hourly: List<HourStat>, val weekly: List<PeriodStat>, val monthly: List<PeriodStat>,
    val productivity: ProductivityStat, val insights: List<Insight>,
) { val estimatedSessions get() = sessions.count { it.estimated } }

object Fmt {
    fun duration(ms: Long): String {
        val s = ms / 1000
        val h = s / 3600; val m = (s % 3600) / 60
        return when { h > 0 -> "${h}h ${m}m"; m > 0 -> "${m}m"; else -> "${s}s" }
    }
    fun seconds(s: Long) = duration(s * 1000)
    fun percent(f: Double) = String.format(Locale.US, "%.1f%%", f * 100)
    fun size(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", bytes / 1048576.0)
    }
    fun iso(ms: Long, zone: ZoneId): String = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(OffsetDateTime.ofInstant(Instant.ofEpochMilli(ms), zone))
    fun cell(t: ColType, v: Any?): String = when {
        v == null -> ""
        t == ColType.DURATION -> seconds((v as Number).toLong())
        t == ColType.PERCENT -> percent((v as Number).toDouble())
        t == ColType.INT -> (v as Number).toLong().toString()
        t == ColType.DECIMAL -> String.format(Locale.US, "%.2f", (v as Number).toDouble())
        else -> v.toString()
    }
}
