package com.screensense.export

import com.screensense.compare.ChangeFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface Block {
    data class H(val text: String, val level: Int = 2) : Block
    data class P(val text: String) : Block
    data class Bullets(val items: List<String>) : Block
    data class T(val table: Table, val maxRows: Int? = null, val note: String? = null) : Block
    /** Horizontal bar chart; values are SECONDS. */
    data class Bars(val title: String, val labels: List<String>, val values: List<Long>) : Block
    /** The one big number of a report. */
    data class Hero(val label: String, val value: String, val note: String?) : Block
    /** A quiet row of 3-4 key figures. */
    data class Stats(val items: List<Pair<String, String>>) : Block
}
data class ReportDoc(val title: String, val subtitle: String, val blocks: List<Block>)

/** Compact tables for documents. Package names, timestamps and raw columns stay in CSV / JSON / Excel. */
object DocTables {
    private fun s(ms: Long) = ms / 1000
    private val dayFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)

    fun apps(d: ReportData, c: ExportConfig): Table {
        val cols = mutableListOf(Col("app", "Application", ColType.TEXT))
        if (c.includeCategories) cols += Col("cat", "Category", ColType.TEXT)
        cols += listOf(Col("t", "Time", ColType.DURATION), Col("s", "Share", ColType.PERCENT), Col("o", "Opens", ColType.INT))
        return Table("doc_apps", "Applications", cols, d.apps.map { a ->
            val r = mutableListOf<Any?>(a.name)
            if (c.includeCategories) r.add(a.category.label)
            r.addAll(listOf(s(a.totalMs), a.share, a.launches)); r.toList()
        })
    }
    fun daily(d: ReportData) = Table("doc_daily", "Days",
        listOf(Col("d", "Day", ColType.TEXT), Col("t", "Total", ColType.DURATION), Col("p", "Productive", ColType.DURATION), Col("o", "Opens", ColType.INT)),
        d.daily.map { listOf(it.date.format(dayFmt), s(it.totalMs), s(it.productiveMs), it.launches) })
    fun hourly(d: ReportData): Table {
        val total = d.hourly.sumOf { it.totalMs }
        return Table("doc_hourly", "Hours", listOf(Col("h", "Hour", ColType.TEXT), Col("t", "Time", ColType.DURATION), Col("s", "Share", ColType.PERCENT)),
            d.hourly.filter { it.totalMs > 0 }.map { listOf("%02d:00".format(it.hour), s(it.totalMs), if (total > 0) it.totalMs.toDouble() / total else 0.0) })
    }
    fun periods(l: List<PeriodStat>, first: String) = Table("doc_periods", first, listOf(Col("p", first, ColType.TEXT), Col("t", "Total", ColType.DURATION), Col("a", "Per day", ColType.DURATION)),
        l.map { listOf(it.label, s(it.totalMs), s(it.avgDailyMs)) })
}

/** One description of the report; PDF, HTML, Markdown and TXT all render these blocks in their own minimal style. */
object ReportBlocks {
    const val APP_ROWS = 15
    const val DAY_ROWS = 45

    fun periodLabel(r: DateRange): String {
        val f = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
        return if (r.start == r.end) r.start.format(f) else "${r.start.format(f)} – ${r.end.format(f)}"
    }

    fun build(d: ReportData, c: ExportConfig): ReportDoc {
        val b = mutableListOf<Block>(); val t = d.totals
        if (c.has(ExportSection.SUMMARY)) {
            b += Block.Hero("Screen time", Fmt.duration(t.totalMs), heroNote(d, c))
            b += Block.Stats(listOf("Productive" to Fmt.duration(t.productiveMs), "Distracting" to Fmt.duration(t.distractingMs), "Opens" to t.launches.toString(),
                if (d.range.days > 1) "Per day" to Fmt.duration(t.avgDailyMs) else "Sessions" to t.sessions.toString()))
            if (c.includeCharts && d.daily.isNotEmpty()) b += trendChart(d)
        }
        if (c.has(ExportSection.APPS)) {
            b += Block.H("Applications")
            b += Block.T(DocTables.apps(d, c), APP_ROWS, more(d.apps.size, APP_ROWS, "apps"))
            if (c.includeCharts && d.apps.isNotEmpty()) { val top = d.apps.take(6); b += Block.Bars("Top apps", top.map { it.name }, top.map { it.totalMs / 1000 }) }
        }
        if (c.has(ExportSection.PRODUCTIVITY)) {
            b += Block.H("Productivity"); b += Block.T(ReportTables.productivity(d))
            if (c.includeCategories) b += Block.T(ReportTables.categoryBreakdown(d))
            b += Block.P("Labels are defaults based on app category unless you changed them. They are a convenience, not a judgement.")
        }
        if (c.has(ExportSection.DAILY)) { b += Block.H("Days"); b += Block.T(DocTables.daily(d), DAY_ROWS, more(d.daily.size, DAY_ROWS, "days")) }
        if (c.has(ExportSection.HOURLY)) {
            b += Block.H("Hours")
            if (c.includeCharts) b += Block.Bars("Time by hour of day", d.hourly.map { "%02d:00".format(it.hour) }, d.hourly.map { it.totalMs / 1000 })
            else b += Block.T(DocTables.hourly(d))
        }
        if (c.has(ExportSection.HISTORY)) {
            b += Block.H("Weeks and months")
            b += Block.T(DocTables.periods(d.weekly, "Week"), 26); b += Block.T(DocTables.periods(d.monthly, "Month"), 24)
        }
        if (c.hasSessions()) {
            b += Block.H("Sessions")
            b += Block.P("${d.sessions.size} sessions recorded, ${d.estimatedSessions} of them estimated. The full list is in the CSV, JSON and Excel exports.")
        }
        if (c.has(ExportSection.INSIGHTS)) {
            val (recs, ins) = d.insights.partition { it.category == "recommendation" }
            b += Block.H("Insights"); b += Block.Bullets(ins.map { it.description })
            if (c.includeRecommendations && recs.isNotEmpty()) { b += Block.H("Suggestions"); b += Block.Bullets(recs.map { it.description }) }
        }
        if (c.includeMetadata) {
            b += Block.H("About this report")
            b += Block.Bullets(listOf(
                "Created ${Fmt.iso(d.generatedAt.toEpochMilli(), d.zone)} · ${d.zone.id} · v${d.appVersion}",
                "${d.estimatedSessions} of ${d.sessions.size} sessions are estimates, inferred from missing or boundary events.",
                "Source: Android usage events collected on this device. Nothing was sent anywhere."))
        }
        return ReportDoc("ScreenSense", periodLabel(d.range), b)
    }

    /** "+50% per day vs the previous period (1h 30m vs 1h per day)": signed change plus both figures. */
    private fun heroNote(d: ReportData, c: ExportConfig): String? {
        val p = d.previous; val t = d.totals
        if (!c.includeComparison || p == null || d.previousRange == null || t.daysWithData == 0 || p.avgDailyMs < ChangeFormat.MIN_TIME_BASE_MS) return null
        val ch = ChangeFormat.percent((t.avgDailyMs - p.avgDailyMs).toDouble() / p.avgDailyMs)
        val multi = d.range.days > 1
        return "${ch.text} ${if (multi) "per day vs the previous period" else "vs the previous day"} (${Fmt.duration(t.avgDailyMs)} vs ${Fmt.duration(p.avgDailyMs)}${if (multi) " per day" else ""})"
    }
    private fun more(n: Int, max: Int, what: String) = if (n > max) "Showing $max of $n $what. Export CSV, JSON or Excel for everything." else null
    private fun trendChart(d: ReportData): Block.Bars =
        if (d.daily.size <= 31) Block.Bars("By day", d.daily.map { it.date.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)) }, d.daily.map { it.totalMs / 1000 })
        else Block.Bars("By week", d.weekly.map { it.label }, d.weekly.map { it.totalMs / 1000 })
}
