package com.screensense.export

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Minimal dependency-free .xlsx writer: quiet header with a hairline, no gridlines, frozen pane, autofilter, typed cells, SUM totals. */
object XlsxWriter {
    private fun esc(s: String): String {
        val sb = StringBuilder(s.length + 8)
        for (ch in s) when {
            ch == '&' -> sb.append("&amp;"); ch == '<' -> sb.append("&lt;"); ch == '>' -> sb.append("&gt;"); ch == '"' -> sb.append("&quot;")
            ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r' -> sb.append(ch)
        }
        return sb.toString()
    }
    fun colName(i: Int): String { var n = i; val sb = StringBuilder(); do { sb.insert(0, 'A' + n % 26); n = n / 26 - 1 } while (n >= 0); return sb.toString() }
    private fun sheetName(raw: String, used: MutableSet<String>): String {
        var n = raw.replace(Regex("[\\[\\]:*?/\\\\]"), " ").take(31).trim().ifEmpty { "Sheet" }
        var i = 2; while (!used.add(n.lowercase())) { n = n.take(28) + " " + i++ }
        return n
    }
    // style ids: 0 default,1 header,2 int,3 percent,4 decimal,5 duration,6 total text,7 total int,8 total pct,9 total decimal,10 total duration
    private fun style(t: ColType, total: Boolean) = when (t) {
        ColType.TEXT -> if (total) 6 else 0; ColType.INT -> if (total) 7 else 2; ColType.PERCENT -> if (total) 8 else 3
        ColType.DECIMAL -> if (total) 9 else 4; ColType.DURATION -> if (total) 10 else 5
    }
    private fun num(t: ColType, v: Number): Double = if (t == ColType.DURATION) v.toDouble() / 86400.0 else v.toDouble()

    private fun sheetXml(t: Table): String {
        val sb = StringBuilder()
        val nCols = t.cols.size; val last = t.rows.size + 1
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
        sb.append("<sheetViews><sheetView showGridLines=\"0\" workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><cols>")
        t.cols.forEachIndexed { i, c ->
            val w = (maxOf(c.title.length, t.rows.take(200).maxOfOrNull { (it[i]?.toString() ?: "").length.coerceAtMost(60) } ?: 0) + 3).coerceIn(10, 60)
            sb.append("<col min=\"${i + 1}\" max=\"${i + 1}\" width=\"$w\" customWidth=\"1\"/>")
        }
        sb.append("</cols><sheetData><row r=\"1\">")
        t.cols.forEachIndexed { i, c -> sb.append("<c r=\"${colName(i)}1\" t=\"inlineStr\" s=\"1\"><is><t>${esc(c.title)}</t></is></c>") }
        sb.append("</row>")
        t.rows.forEachIndexed { ri, row ->
            val r = ri + 2
            sb.append("<row r=\"$r\">")
            t.cols.forEachIndexed { ci, c ->
                val v = row[ci] ?: return@forEachIndexed
                val ref = "${colName(ci)}$r"
                if (c.type == ColType.TEXT) sb.append("<c r=\"$ref\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${esc(v.toString())}</t></is></c>")
                else sb.append("<c r=\"$ref\" s=\"${style(c.type, false)}\"><v>${num(c.type, v as Number)}</v></c>")
            }
            sb.append("</row>")
        }
        if (t.cols.any { it.sum } && t.rows.isNotEmpty()) {
            val r = last + 2
            sb.append("<row r=\"$r\">")
            sb.append("<c r=\"A$r\" t=\"inlineStr\" s=\"6\"><is><t>Total</t></is></c>")
            t.cols.forEachIndexed { ci, c ->
                if (c.sum && ci > 0) {
                    val cached = t.rows.sumOf { (it[ci] as? Number)?.let { n -> num(c.type, n) } ?: 0.0 }
                    sb.append("<c r=\"${colName(ci)}$r\" s=\"${style(c.type, true)}\"><f>SUM(${colName(ci)}2:${colName(ci)}$last)</f><v>$cached</v></c>")
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData><autoFilter ref=\"A1:${colName(nCols - 1)}$last\"/></worksheet>")
        return sb.toString()
    }

    private const val STYLES = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
        "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"[h]:mm:ss\"/></numFmts>" +
        "<fonts count=\"3\"><font><sz val=\"11\"/><color rgb=\"FF111827\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"10\"/><color rgb=\"FF6B7280\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"11\"/><color rgb=\"FF111827\"/><name val=\"Calibri\"/></font></fonts>" +
        "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill></fills>" +
        "<borders count=\"3\"><border><left/><right/><top/><bottom/><diagonal/></border>" +
        "<border><left/><right/><top/><bottom style=\"thin\"><color rgb=\"FFD1D5DB\"/></bottom><diagonal/></border>" +
        "<border><left/><right/><top style=\"thin\"><color rgb=\"FFD1D5DB\"/></top><bottom/><diagonal/></border></borders>" +
        "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs count=\"11\">" +
        "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>" +
        "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"3\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>" +
        "<xf numFmtId=\"10\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>" +
        "<xf numFmtId=\"4\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>" +
        "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>" +
        "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"2\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"3\" fontId=\"2\" fillId=\"0\" borderId=\"2\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"10\" fontId=\"2\" fillId=\"0\" borderId=\"2\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"4\" fontId=\"2\" fillId=\"0\" borderId=\"2\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "<xf numFmtId=\"164\" fontId=\"2\" fillId=\"0\" borderId=\"2\" xfId=\"0\" applyNumberFormat=\"1\" applyFont=\"1\" applyBorder=\"1\"/>" +
        "</cellXfs></styleSheet>"

    fun write(tables: List<Table>, out: OutputStream) {
        val used = mutableSetOf<String>()
        val names = tables.map { sheetName(it.sheet, used) }
        ZipOutputStream(out.buffered()).use { z ->
            fun put(path: String, body: String) { z.putNextEntry(ZipEntry(path)); z.write(body.toByteArray(Charsets.UTF_8)); z.closeEntry() }
            val h = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            put("[Content_Types].xml", h + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
                "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>" +
                tables.indices.joinToString("") { "<Override PartName=\"/xl/worksheets/sheet${it + 1}.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" } + "</Types>")
            put("_rels/.rels", h + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>")
            put("xl/workbook.xml", h + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets>" +
                names.mapIndexed { i, n -> "<sheet name=\"${esc(n)}\" sheetId=\"${i + 1}\" r:id=\"rId${i + 1}\"/>" }.joinToString("") + "</sheets></workbook>")
            put("xl/_rels/workbook.xml.rels", h + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                tables.indices.joinToString("") { "<Relationship Id=\"rId${it + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet${it + 1}.xml\"/>" } +
                "<Relationship Id=\"rId${tables.size + 1}\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>")
            put("xl/styles.xml", STYLES)
            tables.forEachIndexed { i, t -> put("xl/worksheets/sheet${i + 1}.xml", sheetXml(t)) }
        }
    }
}
