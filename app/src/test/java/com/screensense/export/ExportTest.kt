package com.screensense.export

import com.screensense.data.local.entity.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.zip.ZipInputStream

class ExportTest {
    private val zone = ZoneId.of("UTC")
    private val d1 = LocalDate.of(2026, 12, 10)
    private val d2 = LocalDate.of(2026, 12, 11)
    private fun ms(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()

    private fun app(pkg: String, name: String, cat: String, date: LocalDate, dur: Long, launches: Int) =
        AppUsageEntity(packageName = pkg, appName = name, category = cat, usageDate = date.toString(), totalDuration = dur, launchCount = launches, firstUsed = ms(date, 8), lastUsed = ms(date, 22))
    private fun day(date: LocalDate, total: Long, prod: Long, launches: Int, sessions: Int) =
        DailySummaryEntity(date = date.toString(), totalScreenTime = total, productiveTime = prod, entertainmentTime = 0, appLaunchCount = launches, sessionCount = sessions)

    private fun fixture(withPrevious: Boolean = false): ReportData {
        val apps = listOf(
            app("com.insta", "Instagram", "Social Media", d1, 5_400_000, 10), app("com.insta", "Instagram", "Social Media", d2, 3_600_000, 5),
            app("com.docs", "Docs <b>", "Productivity", d1, 1_800_000, 3))
        val sums = listOf(day(d1, 7_200_000, 1_800_000, 13, 13), day(d2, 3_600_000, 0, 5, 5))
        val sessions = listOf(
            UsageSessionEntity(packageName = "com.insta", startTime = ms(d1, 9), endTime = ms(d1, 10, 30), duration = 5_400_000, isEstimated = false),
            UsageSessionEntity(packageName = "com.docs", startTime = ms(d1, 11), endTime = ms(d1, 11, 30), duration = 1_800_000, isEstimated = true),
            UsageSessionEntity(packageName = "com.insta", startTime = ms(d2, 1), endTime = ms(d2, 2), duration = 3_600_000, isEstimated = false))
        val prev = if (withPrevious) listOf(day(d1.minusDays(2), 3_600_000, 0, 4, 4)) else emptyList()
        val range = DateRange(d1, d2)
        return ReportBuilder.build(range, range.previous(), apps, sums, sessions, emptyMap(), prev, zone, Instant.parse("2026-12-14T00:00:00Z"), "test", true)
    }
    private val all = ExportConfig(sections = setOf(ExportSection.COMPLETE), includeRawData = true)

    @Test fun hourlySplitsSessionsAcrossHours() {
        val s = SessionRow("a", "A", ms(d1, 9, 30), ms(d1, 11, 15), false)
        val h = ReportBuilder.hourly(listOf(s), zone)
        assertEquals(30 * 60_000L, h[9].totalMs); assertEquals(60 * 60_000L, h[10].totalMs); assertEquals(15 * 60_000L, h[11].totalMs)
        assertEquals(105 * 60_000L, h.sumOf { it.totalMs })
    }

    @Test fun appsAggregateAcrossDaysAndSharesSumToOne() {
        val d = fixture()
        val insta = d.apps.first()
        assertEquals("Instagram", insta.name); assertEquals(9_000_000L, insta.totalMs); assertEquals(15, insta.launches); assertEquals(2, insta.daysUsed)
        assertEquals(1.0, d.apps.sumOf { it.share }, 1e-9)
        assertEquals(10_800_000L, d.totals.totalMs)
        assertEquals(1_800_000L, d.totals.productiveMs)     // Docs defaults to productive
    }

    @Test fun insightsAreBackedByData() {
        val noPrev = fixture()
        assertTrue(noPrev.insights.any { it.title == "Most used app" && it.description.contains("Instagram") })
        assertFalse(noPrev.insights.any { it.title.startsWith("Compared") })       // no previous data -> no comparison claim
        val withPrev = fixture(withPrevious = true)
        assertTrue(withPrev.insights.any { it.title.startsWith("Compared") })
    }

    @Test fun csvIsUtf8WithBomEscapesAndNeutralisesFormulas() {
        val t = Table("t", "T", listOf(Col("name", "N", ColType.TEXT), Col("share", "S", ColType.PERCENT), Col("secs", "D", ColType.DURATION)),
            listOf(listOf("=HYPERLINK(1)", 0.5, 90L), listOf("a,\"b\"", 0.25, 5L)))
        val out = ByteArrayOutputStream(); CsvWriter.write(t, out)
        val bytes = out.toByteArray()
        assertEquals(listOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()), bytes.take(3))
        val lines = String(bytes, Charsets.UTF_8).removePrefix("\uFEFF").split("\r\n")
        assertEquals("name,share,secs", lines[0]); assertEquals("'=HYPERLINK(1),50.00,90", lines[1]); assertEquals("\"a,\"\"b\"\"\",25.00,5", lines[2])
    }

    @Test fun xlsxIsValidZipWithSheetsFiltersAndTotals() {
        val out = ByteArrayOutputStream(); XlsxWriter.write(ReportTables.workbook(fixture(), all), out)
        val entries = mutableMapOf<String, String>()
        ZipInputStream(out.toByteArray().inputStream()).use { z -> generateSequence { z.nextEntry }.forEach { entries[it.name] = String(z.readBytes()) } }
        assertTrue(entries.keys.containsAll(listOf("[Content_Types].xml", "xl/workbook.xml", "xl/styles.xml", "xl/worksheets/sheet1.xml")))
        val wb = entries["xl/workbook.xml"]!!
        listOf("Dashboard Summary", "Daily Usage", "Application Analytics", "Usage Sessions", "Hourly Statistics", "Weekly Reports", "Monthly Reports", "Insights").forEach { assertTrue(it, wb.contains(it)) }
        val daily = entries.values.first { it.contains("<f>SUM(") }
        assertTrue(daily.contains("<autoFilter"))
        assertEquals("AB", XlsxWriter.colName(27))
    }

    @Test fun jsonMatchesSpecShapeAndRealValues() {
        val out = ByteArrayOutputStream(); JsonWriter.write(fixture(), all, out)
        val root = Json.parseToJsonElement(String(out.toByteArray())).jsonObject
        assertEquals("ScreenSense", root["application"]!!.jsonPrimitive.content)
        assertEquals(10_800L, root["summary"]!!.jsonObject["total_screen_time_seconds"]!!.jsonPrimitive.long)
        assertEquals(3, root["usage_sessions"]!!.jsonArray.size); assertEquals(2, root["applications"]!!.jsonArray.size)
        assertEquals(24, root["hourly_statistics"]!!.jsonArray.size); assertEquals("2026-12-10", root["period"]!!.jsonObject["start"]!!.jsonPrimitive.content)
    }

    @Test fun sectionsAreRespected() {
        val cfg = ExportConfig(sections = setOf(ExportSection.DAILY))
        val out = ByteArrayOutputStream(); JsonWriter.write(fixture(), cfg, out)
        val root = Json.parseToJsonElement(String(out.toByteArray())).jsonObject
        assertEquals(2, root["daily_usage"]!!.jsonArray.size); assertEquals(0, root["applications"]!!.jsonArray.size); assertNull(root["summary"])
        assertEquals(listOf("Daily"), ReportTables.csvSet(fixture(), cfg).map { it.first })
    }

    @Test fun documentsAreMinimalAndEscaped() {
        val d = fixture(withPrevious = true); val doc = ReportBlocks.build(d, all)
        val md = MarkdownWriter.render(doc); val txt = TextWriter.render(doc); val html = HtmlWriter.render(doc)
        // one hero number first, then quiet figures
        assertTrue(doc.blocks.first() is Block.Hero); assertTrue(doc.blocks[1] is Block.Stats)
        assertEquals("3h 0m", (doc.blocks.first() as Block.Hero).value)
        assertEquals("+50% per day vs the previous period (1h 30m vs 1h 0m per day)", (doc.blocks.first() as Block.Hero).note)
        // documents are compact: no package names or timestamps (those stay in CSV / JSON / Excel)
        listOf(md, txt, html).forEach { assertFalse(it.contains("com.insta")); assertFalse(it.contains("+00:00")) }
        val csv = ByteArrayOutputStream().also { CsvWriter.write(ReportTables.apps(d, all), it) }.toString("UTF-8")
        assertTrue(csv.contains("com.insta"))
        assertTrue(md.contains("| ---")); assertTrue(md.contains("Instagram")); assertTrue(md.contains("### Applications"))
        assertTrue(txt.contains("APPLICATIONS")); assertTrue(txt.contains("SCREEN TIME"))
        assertTrue(html.trimEnd().endsWith("</html>")); assertTrue(html.contains("class='hero'"))
        assertTrue(html.contains("Docs &lt;b&gt;")); assertFalse(html.contains("Docs <b>"))
        assertTrue(html.contains("<svg")); assertFalse(html.contains("<script")); assertFalse(html.contains("<link"))   // offline, no external assets
        assertTrue(html.contains("prefers-color-scheme:dark")); assertTrue(html.contains("@media print"))
    }

    @Test fun periodLabelIsReadable() {
        assertEquals("10 Dec 2026 – 11 Dec 2026", ReportBlocks.periodLabel(DateRange(d1, d2)))
        assertEquals("10 Dec 2026", ReportBlocks.periodLabel(DateRange(d1, d1)))
    }

    @Test fun periodsAndFileNames() {
        val today = LocalDate.of(2026, 12, 14)
        assertEquals(DateRange(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)), Periods.resolve(ExportPeriodType.PREVIOUS_MONTH, today, null, null, null))
        assertEquals(DateRange(LocalDate.of(2026, 12, 8), today), Periods.resolve(ExportPeriodType.LAST_7, today, null, null, null))
        val r = DateRange(d1, d2)
        assertEquals("2026-12-14", FileNames.tag(ExportConfig(), r, today))
        assertEquals("2026-12-10_to_2026-12-11", FileNames.tag(ExportConfig(period = ExportPeriodType.CUSTOM), r, today))
        assertEquals("a_3.pdf", FileNames.unique("a.pdf") { it == "a.pdf" || it == "a_2.pdf" })
    }

    @Test fun validatorAcceptsGoodAndRejectsBadFiles() {
        val good = File.createTempFile("x", ".json"); good.outputStream().use { JsonWriter.write(fixture(), all, it) }
        assertNull(Validator.validate(ExportFormat.JSON, good))
        val bad = File.createTempFile("x", ".json"); bad.writeText("{\"nope\":1}")
        assertNotNull(Validator.validate(ExportFormat.JSON, bad))
        val xlsx = File.createTempFile("x", ".xlsx"); xlsx.outputStream().use { XlsxWriter.write(ReportTables.workbook(fixture(), all), it) }
        assertNull(Validator.validate(ExportFormat.XLSX, xlsx))
        assertNotNull(Validator.validate(ExportFormat.PDF, bad))
        listOf(good, bad, xlsx).forEach { it.delete() }
    }
}
