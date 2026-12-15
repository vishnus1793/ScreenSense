package com.screensense.export

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToStream
import java.io.OutputStream
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

object CsvWriter {
    /** Text starting with = + - @ would be run as a formula by spreadsheets, so neutralise it. */
    fun text(v: String): String {
        val safe = if (v.isNotEmpty() && v[0] in "=+-@\t\r") "'$v" else v
        return if (safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }
    private fun cell(c: Col, v: Any?): String = when {
        v == null -> ""
        c.type == ColType.TEXT -> text(v.toString())
        c.type == ColType.PERCENT -> java.lang.String.format(java.util.Locale.US, "%.2f", (v as Number).toDouble() * 100)
        c.type == ColType.DECIMAL -> java.lang.String.format(java.util.Locale.US, "%.2f", (v as Number).toDouble())
        else -> (v as Number).toLong().toString()
    }
    /** UTF-8 with BOM (so Excel detects the encoding), CRLF line ends, snake_case headers, seconds / percent units. */
    fun write(t: Table, out: OutputStream) {
        val w = out.bufferedWriter(Charsets.UTF_8)
        w.write("\uFEFF")
        w.write(t.cols.joinToString(",") { it.key }); w.write("\r\n")
        for (r in t.rows) { w.write(t.cols.indices.joinToString(",") { cell(t.cols[it], r[it]) }); w.write("\r\n") }
        w.flush()
    }
}

@Serializable data class JPeriod(val start: String, val end: String)
@Serializable data class JComparison(@SerialName("previous_start") val previousStart: String, @SerialName("previous_end") val previousEnd: String,
    @SerialName("previous_total_seconds") val previousTotalSeconds: Long, @SerialName("average_daily_change_percent") val averageDailyChangePercent: Double? = null)
@Serializable data class JSummary(
    @SerialName("total_screen_time_seconds") val totalScreenTimeSeconds: Long, @SerialName("productive_time_seconds") val productiveTimeSeconds: Long,
    @SerialName("distracting_time_seconds") val distractingTimeSeconds: Long, @SerialName("entertainment_time_seconds") val entertainmentTimeSeconds: Long,
    @SerialName("total_app_launches") val totalAppLaunches: Int, @SerialName("total_sessions") val totalSessions: Int,
    @SerialName("days_with_data") val daysWithData: Int, @SerialName("average_daily_seconds") val averageDailySeconds: Long,
    val comparison: JComparison? = null)
@Serializable data class JApp(@SerialName("package_name") val packageName: String, @SerialName("app_name") val appName: String,
    val category: String? = null, val productivity: String? = null, @SerialName("total_seconds") val totalSeconds: Long,
    @SerialName("share_percent") val sharePercent: Double, val launches: Int, @SerialName("average_session_seconds") val averageSessionSeconds: Long,
    @SerialName("days_used") val daysUsed: Int, @SerialName("first_used") val firstUsed: String, @SerialName("last_used") val lastUsed: String)
@Serializable data class JDay(val date: String, @SerialName("total_seconds") val totalSeconds: Long, @SerialName("productive_seconds") val productiveSeconds: Long,
    @SerialName("entertainment_seconds") val entertainmentSeconds: Long, val launches: Int, val sessions: Int)
@Serializable data class JSession(@SerialName("package_name") val packageName: String, @SerialName("app_name") val appName: String,
    val start: String, val end: String, @SerialName("duration_seconds") val durationSeconds: Long, val estimated: Boolean)
@Serializable data class JHour(val hour: Int, @SerialName("total_seconds") val totalSeconds: Long)
@Serializable data class JPeriodStat(val period: String, @SerialName("days_with_data") val daysWithData: Int, @SerialName("total_seconds") val totalSeconds: Long,
    @SerialName("average_daily_seconds") val averageDailySeconds: Long, val launches: Int)
@Serializable data class JInsight(val title: String, val description: String, val category: String, val priority: Int)
@Serializable data class JMeta(@SerialName("generated_by") val generatedBy: String, @SerialName("app_version") val appVersion: String,
    val timezone: String, @SerialName("estimated_sessions") val estimatedSessions: Int, val notes: String)
@Serializable data class JsonExport(
    val application: String, @SerialName("export_date") val exportDate: String, val period: JPeriod, val summary: JSummary? = null,
    val applications: List<JApp> = emptyList(), @SerialName("daily_usage") val dailyUsage: List<JDay> = emptyList(),
    @SerialName("usage_sessions") val usageSessions: List<JSession> = emptyList(), @SerialName("hourly_statistics") val hourlyStatistics: List<JHour> = emptyList(),
    val weekly: List<JPeriodStat> = emptyList(), val monthly: List<JPeriodStat> = emptyList(),
    val insights: List<JInsight> = emptyList(), val metadata: JMeta? = null,
)

object JsonWriter {
    @OptIn(ExperimentalSerializationApi::class)
    val json = Json { prettyPrint = true; encodeDefaults = true; explicitNulls = false }

    fun model(d: ReportData, c: ExportConfig): JsonExport {
        val t = d.totals; val p = d.previous
        val wantSummary = c.has(ExportSection.SUMMARY) || c.has(ExportSection.PRODUCTIVITY)
        val summary = if (!wantSummary) null else JSummary(t.totalMs / 1000, t.productiveMs / 1000, t.distractingMs / 1000, t.entertainmentMs / 1000,
            t.launches, t.sessions, t.daysWithData, t.avgDailyMs / 1000,
            if (c.includeComparison && p != null && d.previousRange != null) JComparison(d.previousRange.start.toString(), d.previousRange.end.toString(), p.totalMs / 1000,
                if (p.avgDailyMs > 0 && t.daysWithData > 0) (t.avgDailyMs - p.avgDailyMs).toDouble() / p.avgDailyMs * 100 else null) else null)
        fun per(l: List<PeriodStat>) = l.map { JPeriodStat(it.label, it.daysWithData, it.totalMs / 1000, it.avgDailyMs / 1000, it.launches) }
        return JsonExport(
            "ScreenSense", Fmt.iso(d.generatedAt.toEpochMilli(), d.zone), JPeriod(d.range.start.toString(), d.range.end.toString()), summary,
            if (c.has(ExportSection.APPS)) d.apps.map { JApp(it.pkg, it.name, if (c.includeCategories) it.category.label else null, if (c.includeCategories) it.productivity.name.lowercase() else null,
                it.totalMs / 1000, it.share * 100, it.launches, it.avgSessionMs / 1000, it.daysUsed, Fmt.iso(it.firstUsed, d.zone), Fmt.iso(it.lastUsed, d.zone)) } else emptyList(),
            if (c.has(ExportSection.DAILY)) d.daily.map { JDay(it.date.toString(), it.totalMs / 1000, it.productiveMs / 1000, it.entertainmentMs / 1000, it.launches, it.sessions) } else emptyList(),
            if (c.hasSessions()) d.sessions.map { JSession(it.pkg, it.appName, Fmt.iso(it.start, d.zone), Fmt.iso(it.end, d.zone), it.durationMs / 1000, it.estimated) } else emptyList(),
            if (c.has(ExportSection.HOURLY)) d.hourly.map { JHour(it.hour, it.totalMs / 1000) } else emptyList(),
            if (c.has(ExportSection.HISTORY)) per(d.weekly) else emptyList(), if (c.has(ExportSection.HISTORY)) per(d.monthly) else emptyList(),
            if (c.has(ExportSection.INSIGHTS)) d.insights.filter { c.includeRecommendations || it.category != "recommendation" }.map { JInsight(it.title, it.description, it.category, it.priority) } else emptyList(),
            if (c.includeMetadata) JMeta("ScreenSense", d.appVersion, d.zone.id, d.estimatedSessions,
                "Durations in seconds. Timestamps ISO-8601 with offset. Estimated sessions were inferred from missing or boundary events.") else null,
        )
    }

    @OptIn(ExperimentalSerializationApi::class)
    fun write(d: ReportData, c: ExportConfig, out: OutputStream) { json.encodeToStream(JsonExport.serializer(), model(d, c), out) }
}

object MarkdownWriter {
    private fun esc(s: String) = s.replace("|", "\\|").replace("\n", " ")
    fun render(doc: ReportDoc): String = buildString {
        append("# ${doc.title}\n\n_${doc.subtitle}_\n\n")
        for (b in doc.blocks) when (b) {
            is Block.Hero -> { append("**${b.label.uppercase()}**\n\n## ${b.value}\n\n"); b.note?.let { append("_${it}_\n\n") } }
            is Block.Stats -> {
                append("| " + b.items.joinToString(" | ") { esc(it.first) } + " |\n|" + b.items.joinToString("|") { " ---: " } + "|\n")
                append("| " + b.items.joinToString(" | ") { "**${esc(it.second)}**" } + " |\n\n")
            }
            is Block.H -> append("---\n\n### ${b.text}\n\n")
            is Block.P -> append("${b.text}\n\n")
            is Block.Bullets -> { b.items.forEach { append("- ${esc(it)}\n") }; append("\n") }
            is Block.T -> {
                append("| " + b.table.cols.joinToString(" | ") { esc(it.title) } + " |\n")
                append("|" + b.table.cols.joinToString("|") { if (it.type == ColType.TEXT) " --- " else " ---: " } + "|\n")
                b.table.display(b.maxRows).forEach { r -> append("| " + r.joinToString(" | ") { esc(it) } + " |\n") }
                append("\n"); b.note?.let { append("_${it}_\n\n") }
            }
            is Block.Bars -> {
                append("**${b.title}**\n\n```\n")
                val max = (b.values.maxOrNull() ?: 1L).coerceAtLeast(1); val w = b.labels.maxOfOrNull { it.length.coerceAtMost(18) } ?: 0
                b.labels.forEachIndexed { i, l -> append(l.take(18).padEnd(w) + "  " + "\u2501".repeat((b.values[i] * 24 / max).toInt().coerceAtLeast(if (b.values[i] > 0) 1 else 0)) + "  " + Fmt.seconds(b.values[i]) + "\n") }
                append("```\n\n")
            }
        }
    }
}

object TextWriter {
    fun render(doc: ReportDoc): String = buildString {
        append(doc.title.uppercase() + "\n" + doc.subtitle + "\n")
        for (b in doc.blocks) when (b) {
            is Block.Hero -> { append("\n${b.label.uppercase()}\n${b.value}\n"); b.note?.let { append("$it\n") } }
            is Block.Stats -> { append("\n"); val w = b.items.maxOf { it.first.length }; b.items.forEach { append("  " + it.first.padEnd(w) + "   " + it.second + "\n") } }
            is Block.H -> append("\n\n${b.text.uppercase()}\n" + "\u2500".repeat(b.text.length.coerceAtLeast(8)) + "\n")
            is Block.P -> append("${b.text}\n")
            is Block.Bullets -> b.items.forEach { append("  - $it\n") }
            is Block.T -> {
                val t = b.table; val rows = t.display(b.maxRows); val heads = t.cols.map { it.title }
                val widths = heads.indices.map { i -> minOf(34, maxOf(heads[i].length, rows.maxOfOrNull { it[i].length } ?: 0)) }
                fun line(cells: List<String>) = cells.indices.joinToString("   ") { i ->
                    val s = cells[i].take(widths[i]); if (t.cols[i].type == ColType.TEXT) s.padEnd(widths[i]) else s.padStart(widths[i]) }.trimEnd()
                append(line(heads) + "\n"); rows.forEach { append(line(it) + "\n") }; b.note?.let { append("\n$it\n") }; append("\n")
            }
            is Block.Bars -> {
                append("\n${b.title}\n"); val max = (b.values.maxOrNull() ?: 1L).coerceAtLeast(1); val w = b.labels.maxOfOrNull { it.length.coerceAtMost(18) } ?: 0
                b.labels.forEachIndexed { i, l -> append("  " + l.take(18).padEnd(w) + "  " + "\u2501".repeat((b.values[i] * 24 / max).toInt().coerceAtLeast(if (b.values[i] > 0) 1 else 0)) + "  " + Fmt.seconds(b.values[i]) + "\n") }
                append("\n")
            }
        }
        append("\n")
    }
}

/** The ring mark as inline SVG (same geometry as the launcher icon). */
object BrandMark {
    fun svg(px: Int): String {
        fun pt(deg: Double): String { val a = Math.toRadians(deg); return String.format(Locale.US, "%.2f,%.2f", 54 + 26 * cos(a), 54 + 26 * sin(a)) }
        return "<svg viewBox='22 22 64 64' width='$px' height='$px' aria-hidden='true'>" +
            "<path d='M${pt(-70.0)} A26,26 0 1,1 ${pt(150.0)}' fill='none' stroke='#7C5CFC' stroke-width='9' stroke-linecap='round'/>" +
            "<path d='M${pt(180.0)} A26,26 0 0,1 ${pt(260.0)}' fill='none' stroke='#22C7A9' stroke-width='9' stroke-linecap='round'/>" +
            "<circle cx='54' cy='54' r='6' fill='currentColor'/></svg>"
    }
}

object HtmlWriter {
    fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;")
    private const val CSS = ":root{--bg:#fff;--fg:#111827;--mut:#6b7280;--line:#e5e7eb;--acc:#7c5cfc}" +
        "@media(prefers-color-scheme:dark){:root{--bg:#0b0f19;--fg:#f3f4f6;--mut:#9aa4b2;--line:#1f2937}}" +
        "*{box-sizing:border-box}html{-webkit-text-size-adjust:100%}" +
        "body{margin:0;background:var(--bg);color:var(--fg);font:15px/1.6 -apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif}" +
        "main{max-width:720px;margin:0 auto;padding:56px 24px 72px}" +
        ".brand{display:flex;align-items:center;gap:10px;font-weight:500;letter-spacing:.01em}" +
        ".period{color:var(--mut);margin:6px 0 0}" +
        ".hero{margin:56px 0 8px}.hero .l,.stats .k{font-size:11px;letter-spacing:.14em;text-transform:uppercase;color:var(--mut);font-weight:600}" +
        ".hero .v{font-size:72px;font-weight:300;letter-spacing:-.035em;line-height:1.05;margin:6px 0 4px}.hero .n{color:var(--mut)}" +
        ".stats{display:grid;grid-template-columns:repeat(auto-fit,minmax(110px,1fr));gap:24px;margin:32px 0 8px}" +
        ".stats .x{font-size:22px;font-weight:400;margin-top:2px}" +
        "h2{font-size:11px;letter-spacing:.14em;text-transform:uppercase;color:var(--mut);font-weight:600;margin:56px 0 16px;padding-top:20px;border-top:1px solid var(--line)}" +
        "table{width:100%;border-collapse:collapse;font-size:14px;font-variant-numeric:tabular-nums;margin:0 0 8px}" +
        "th{font-size:10.5px;letter-spacing:.12em;text-transform:uppercase;color:var(--mut);font-weight:600;text-align:left;padding:0 12px 8px 0;border-bottom:1px solid var(--line)}" +
        "td{padding:9px 12px 9px 0;border-bottom:1px solid var(--line);white-space:nowrap}td.n,th.n{text-align:right;padding-right:0}.scroll{overflow-x:auto}" +
        ".note,p.p{color:var(--mut);font-size:13px}ul{list-style:none;padding:0;margin:0}li{padding:9px 0;border-bottom:1px solid var(--line)}" +
        ".chart{margin:12px 0 20px}.ct{font-size:12px;color:var(--mut);margin-bottom:4px}svg text{fill:var(--fg);font-size:12px;font-family:inherit}svg .m{fill:var(--mut)}svg .b{fill:var(--acc)}" +
        "footer{margin-top:64px;color:var(--mut);font-size:12px}" +
        "@media print{body{background:#fff;color:#111}main{padding:0}h2,.chart,tr{break-inside:avoid}}"

    private fun svg(b: Block.Bars): String {
        val rowH = 24; val labelW = 130; val w = 640; val barMax = w - labelW - 72
        val max = (b.values.maxOrNull() ?: 1L).coerceAtLeast(1)
        val sb = StringBuilder("<svg viewBox='0 0 $w ${b.labels.size * rowH + 4}' width='100%' role='img' aria-label='${esc(b.title)}'>")
        b.labels.forEachIndexed { i, l ->
            val y = i * rowH; val bw = (barMax * b.values[i] / max).toInt().coerceAtLeast(if (b.values[i] > 0) 3 else 0)
            sb.append("<text x='0' y='${y + 15}'>${esc(l.take(20))}</text><rect class='b' x='$labelW' y='${y + 9}' width='$bw' height='5' rx='2.5'/>")
            sb.append("<text class='m' x='${labelW + bw + 8}' y='${y + 15}'>${esc(Fmt.seconds(b.values[i]))}</text>")
        }
        return sb.append("</svg>").toString()
    }

    fun render(doc: ReportDoc): String = buildString {
        append("<!DOCTYPE html>\n<html lang='en'><head><meta charset='utf-8'><meta name='viewport' content='width=device-width, initial-scale=1'><meta name='color-scheme' content='light dark'>")
        append("<title>${esc(doc.title)} · ${esc(doc.subtitle)}</title><style>$CSS</style></head><body><main>\n")
        append("<header><div class='brand'>${BrandMark.svg(26)}<span>${esc(doc.title)}</span></div><p class='period'>${esc(doc.subtitle)}</p></header>\n")
        for (b in doc.blocks) when (b) {
            is Block.Hero -> append("<section class='hero'><div class='l'>${esc(b.label)}</div><div class='v'>${esc(b.value)}</div>" + (b.note?.let { "<div class='n'>${esc(it)}</div>" } ?: "") + "</section>\n")
            is Block.Stats -> append("<div class='stats'>" + b.items.joinToString("") { "<div><div class='k'>${esc(it.first)}</div><div class='x'>${esc(it.second)}</div></div>" } + "</div>\n")
            is Block.H -> append("<h2>${esc(b.text)}</h2>\n")
            is Block.P -> append("<p class='p'>${esc(b.text)}</p>\n")
            is Block.Bullets -> append("<ul>" + b.items.joinToString("") { "<li>${esc(it)}</li>" } + "</ul>\n")
            is Block.T -> {
                val t = b.table
                append("<div class='scroll'><table><thead><tr>" + t.cols.joinToString("") { "<th class='${if (it.type == ColType.TEXT) "" else "n"}'>${esc(it.title)}</th>" } + "</tr></thead><tbody>")
                t.display(b.maxRows).forEach { r -> append("<tr>" + r.indices.joinToString("") { i -> "<td class='${if (t.cols[i].type == ColType.TEXT) "" else "n"}'>${esc(r[i])}</td>" } + "</tr>") }
                append("</tbody></table></div>"); b.note?.let { append("<p class='note'>${esc(it)}</p>") }; append("\n")
            }
            is Block.Bars -> append("<div class='chart'><div class='ct'>${esc(b.title)}</div>${svg(b)}</div>\n")
        }
        append("<footer>Generated on your device by ScreenSense.</footer>\n</main></body></html>\n")
    }
}
