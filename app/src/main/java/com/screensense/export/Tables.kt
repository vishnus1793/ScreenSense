package com.screensense.export

enum class ColType { TEXT, INT, DECIMAL, PERCENT, DURATION }
/** DURATION values are SECONDS (Long); PERCENT values are fractions (0..1). */
data class Col(val key: String, val title: String, val type: ColType, val sum: Boolean = false)
data class Table(val key: String, val sheet: String, val cols: List<Col>, val rows: List<List<Any?>>) {
    fun display(maxRows: Int? = null): List<List<String>> =
        (if (maxRows != null) rows.take(maxRows) else rows).map { r -> cols.mapIndexed { i, c -> Fmt.cell(c.type, r[i]) } }
}

object ReportTables {
    private fun s(ms: Long) = ms / 1000
    private fun T(k: String, n: String, c: List<Col>, r: List<List<Any?>>) = Table(k, n, c, r)

    fun summary(d: ReportData, c: ExportConfig): Table {
        val t = d.totals
        val rows = mutableListOf<List<Any?>>()
        fun txt(m: String, v: String) = rows.add(listOf(m, v, null, ""))
        fun dur(m: String, ms: Long) = rows.add(listOf(m, Fmt.duration(ms), s(ms).toDouble(), "seconds"))
        fun cnt(m: String, n: Number) = rows.add(listOf(m, n.toString(), n.toDouble(), "count"))
        txt("Report period", "${d.range.start} to ${d.range.end}")
        cnt("Days in period", d.range.days); cnt("Days with data", t.daysWithData)
        dur("Total screen time", t.totalMs); dur("Average per day with data", t.avgDailyMs)
        dur("Productive time", t.productiveMs); dur("Distracting time", t.distractingMs); dur("Entertainment time", t.entertainmentMs)
        cnt("Total app launches", t.launches); cnt("Sessions", t.sessions)
        dur("Average session duration", if (t.sessions > 0) t.totalMs / t.sessions else 0)
        d.apps.firstOrNull()?.let { rows.add(listOf("Most used app", it.name, s(it.totalMs).toDouble(), "seconds")) }
        if (t.totalMs > 0) {
            rows.add(listOf("Productive share", Fmt.percent(t.productiveMs.toDouble() / t.totalMs), t.productiveMs.toDouble() * 100 / t.totalMs, "percent"))
            rows.add(listOf("Distracting share", Fmt.percent(t.distractingMs.toDouble() / t.totalMs), t.distractingMs.toDouble() * 100 / t.totalMs, "percent"))
        }
        val p = d.previous
        if (c.includeComparison && p != null && d.previousRange != null) {
            txt("Previous period", "${d.previousRange.start} to ${d.previousRange.end}")
            dur("Previous period total", p.totalMs)
            if (p.avgDailyMs > 0 && t.daysWithData > 0) {
                val ch = (t.avgDailyMs - p.avgDailyMs).toDouble() / p.avgDailyMs * 100
                rows.add(listOf("Change in average daily time", String.format(java.util.Locale.US, "%+.1f%%", ch), ch, "percent"))
            }
        }
        return T("summary", "Dashboard Summary",
            listOf(Col("metric", "Metric", ColType.TEXT), Col("value", "Value", ColType.TEXT), Col("value_raw", "Raw value", ColType.DECIMAL), Col("unit", "Unit", ColType.TEXT)), rows)
    }

    fun daily(d: ReportData) = T("daily", "Daily Usage",
        listOf(Col("date", "Date", ColType.TEXT), Col("total_seconds", "Total time", ColType.DURATION, true), Col("productive_seconds", "Productive", ColType.DURATION, true),
            Col("entertainment_seconds", "Entertainment", ColType.DURATION, true), Col("launches", "Launches", ColType.INT, true), Col("sessions", "Sessions", ColType.INT, true),
            Col("avg_session_seconds", "Avg session", ColType.DURATION)),
        d.daily.map { listOf(it.date.toString(), s(it.totalMs), s(it.productiveMs), s(it.entertainmentMs), it.launches, it.sessions, if (it.sessions > 0) s(it.totalMs) / it.sessions else 0L) })

    fun apps(d: ReportData, c: ExportConfig): Table {
        val cols = mutableListOf(Col("rank", "#", ColType.INT), Col("app_name", "Application", ColType.TEXT), Col("package", "Package", ColType.TEXT))
        if (c.includeCategories) { cols += Col("category", "Category", ColType.TEXT); cols += Col("productivity", "Productivity", ColType.TEXT) }
        cols += listOf(Col("total_seconds", "Total time", ColType.DURATION, true), Col("share", "Share", ColType.PERCENT, true), Col("launches", "Launches", ColType.INT, true),
            Col("avg_session_seconds", "Avg session", ColType.DURATION), Col("days_used", "Days used", ColType.INT),
            Col("first_used", "First used", ColType.TEXT), Col("last_used", "Last used", ColType.TEXT))
        val rows = d.apps.mapIndexed { i, a ->
            val r = mutableListOf<Any?>(i + 1, a.name, a.pkg)
            if (c.includeCategories) { r.add(a.category.label); r.add(a.productivity.name.lowercase()) }
            r.addAll(listOf(s(a.totalMs), a.share, a.launches, s(a.avgSessionMs), a.daysUsed, Fmt.iso(a.firstUsed, d.zone), Fmt.iso(a.lastUsed, d.zone)))
            r.toList()
        }
        return T("apps", "Application Analytics", cols, rows)
    }

    fun sessions(d: ReportData) = T("sessions", "Usage Sessions",
        listOf(Col("package", "Package", ColType.TEXT), Col("app_name", "Application", ColType.TEXT), Col("start", "Start", ColType.TEXT), Col("end", "End", ColType.TEXT),
            Col("duration_seconds", "Duration", ColType.DURATION, true), Col("estimated", "Estimated", ColType.TEXT)),
        d.sessions.map { listOf(it.pkg, it.appName, Fmt.iso(it.start, d.zone), Fmt.iso(it.end, d.zone), s(it.durationMs), if (it.estimated) "yes" else "no") })

    fun hourly(d: ReportData): Table {
        val total = d.hourly.sumOf { it.totalMs }
        return T("hourly", "Hourly Statistics",
            listOf(Col("hour", "Hour", ColType.INT), Col("range", "Range", ColType.TEXT), Col("total_seconds", "Total time", ColType.DURATION, true), Col("share", "Share", ColType.PERCENT, true)),
            d.hourly.map { listOf(it.hour, String.format(java.util.Locale.US, "%02d:00-%02d:00", it.hour, (it.hour + 1) % 24), s(it.totalMs), if (total > 0) it.totalMs.toDouble() / total else 0.0) })
    }

    private fun periodCols(first: String) = listOf(Col("period", first, ColType.TEXT), Col("days_with_data", "Days with data", ColType.INT, true),
        Col("total_seconds", "Total time", ColType.DURATION, true), Col("avg_daily_seconds", "Avg per day", ColType.DURATION), Col("launches", "Launches", ColType.INT, true))
    private fun periodRows(l: List<PeriodStat>) = l.map { listOf(it.label, it.daysWithData, s(it.totalMs), s(it.avgDailyMs), it.launches) }
    fun weekly(d: ReportData) = T("weekly", "Weekly Reports", periodCols("Week"), periodRows(d.weekly))
    fun monthly(d: ReportData) = T("monthly", "Monthly Reports", periodCols("Month"), periodRows(d.monthly))
    fun history(d: ReportData) = T("history", "History",
        listOf(Col("period_type", "Type", ColType.TEXT)) + periodCols("Period"),
        d.weekly.map { listOf("week") + periodRows(listOf(it))[0] } + d.monthly.map { listOf("month") + periodRows(listOf(it))[0] })

    fun insights(d: ReportData) = T("insights", "Insights",
        listOf(Col("priority", "Priority", ColType.INT), Col("category", "Category", ColType.TEXT), Col("title", "Title", ColType.TEXT), Col("description", "Description", ColType.TEXT)),
        d.insights.map { listOf(it.priority, it.category, it.title, it.description) })

    fun categoriesMap(d: ReportData) = T("categories", "Application Categories",
        listOf(Col("package", "Package", ColType.TEXT), Col("app_name", "Application", ColType.TEXT), Col("category", "Category", ColType.TEXT), Col("productivity_type", "Productivity type", ColType.TEXT)),
        d.apps.map { listOf(it.pkg, it.name, it.category.label, it.productivity.name.lowercase()) })

    fun productivity(d: ReportData): Table {
        val p = d.productivity; val tot = (p.productiveMs + p.neutralMs + p.distractingMs).coerceAtLeast(1)
        return T("productivity", "Productivity",
            listOf(Col("type", "Type", ColType.TEXT), Col("total_seconds", "Total time", ColType.DURATION, true), Col("share", "Share", ColType.PERCENT, true)),
            listOf(listOf("Productive", s(p.productiveMs), p.productiveMs.toDouble() / tot), listOf("Neutral", s(p.neutralMs), p.neutralMs.toDouble() / tot),
                listOf("Distracting", s(p.distractingMs), p.distractingMs.toDouble() / tot)))
    }

    fun categoryBreakdown(d: ReportData) = T("category_breakdown", "Categories",
        listOf(Col("category", "Category", ColType.TEXT), Col("total_seconds", "Total time", ColType.DURATION, true), Col("share", "Share", ColType.PERCENT, true)),
        d.categories.map { listOf(it.category.label, s(it.totalMs), it.share) })

    /** CSV files: (file stem, table). Durations are always in seconds, shares in percent. */
    fun csvSet(d: ReportData, c: ExportConfig): List<Pair<String, Table>> {
        val out = mutableListOf<Pair<String, Table>>()
        if (c.has(ExportSection.SUMMARY) || c.has(ExportSection.PRODUCTIVITY)) out += "Summary" to summary(d, c)
        if (c.has(ExportSection.APPS)) out += "Usage" to apps(d, c)
        if (c.has(ExportSection.DAILY)) out += "Daily" to daily(d)
        if (c.has(ExportSection.HOURLY)) out += "Hourly" to hourly(d)
        if (c.hasSessions()) out += "Sessions" to sessions(d)
        if (c.includeCategories && c.has(ExportSection.APPS)) out += "Categories" to categoriesMap(d)
        if (c.has(ExportSection.HISTORY)) out += "History" to history(d)
        if (c.has(ExportSection.INSIGHTS)) out += "Insights" to insights(d)
        return out
    }

    const val XLSX_MAX_ROWS = 1_000_000
    fun workbook(d: ReportData, c: ExportConfig): List<Table> {
        val out = mutableListOf<Table>()
        if (c.has(ExportSection.SUMMARY)) out += summary(d, c)
        if (c.has(ExportSection.DAILY)) out += daily(d)
        if (c.has(ExportSection.APPS)) out += apps(d, c)
        if (c.hasSessions()) sessions(d).let { out += it.copy(rows = it.rows.take(XLSX_MAX_ROWS)) }
        if (c.has(ExportSection.HOURLY)) out += hourly(d)
        if (c.has(ExportSection.HISTORY)) { out += weekly(d); out += monthly(d) }
        if (c.has(ExportSection.PRODUCTIVITY)) out += productivity(d)
        if (c.has(ExportSection.INSIGHTS)) out += insights(d)
        return out.ifEmpty { listOf(summary(d, c)) }
    }
}
