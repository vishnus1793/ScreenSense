package com.screensense.data.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.screensense.export.*
import java.io.OutputStream

/**
 * Minimal A4 report: brand ring, one large light number, quiet figures, hairlines, no fills.
 * Pages are drawn one at a time; long tables continue on the next page with their header repeated.
 */
object PdfWriter {
    private const val W = 595; private const val H = 842; private const val M = 48f
    private const val ACCENT = 0xFF7C5CFC.toInt(); private const val TEAL = 0xFF22C7A9.toInt()
    private const val INK = 0xFF111827.toInt(); private const val GRAY = 0xFF6B7280.toInt(); private const val LINE = 0xFFE5E7EB.toInt()

    private fun paint(size: Float, color: Int = INK, family: String = "sans-serif", align: Paint.Align = Paint.Align.LEFT, spacing: Float = 0f) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = size; this.color = color; typeface = Typeface.create(family, Typeface.NORMAL); textAlign = align; letterSpacing = spacing }
    private val hair = Paint().apply { color = LINE; strokeWidth = 0.6f }

    private class Pager(val pdf: PdfDocument) {
        var page: PdfDocument.Page? = null; var c: Canvas? = null; var n = 0; var y = M
        val canvas: Canvas get() = c!!
        fun next() { finish(); n++; page = pdf.startPage(PdfDocument.PageInfo.Builder(W, H, n).create()); c = page!!.canvas; y = M }
        fun need(h: Float) { if (page == null || y + h > H - M - 20) next() }
        fun finish() {
            val p = page ?: return
            canvas.drawText("ScreenSense  ·  $n", W / 2f, H - 26f, paint(7.5f, GRAY, align = Paint.Align.CENTER, spacing = 0.08f))
            pdf.finishPage(p); page = null
        }
    }

    private fun wrap(text: String, p: Paint, width: Float): List<String> {
        val out = mutableListOf<String>(); var line = ""
        for (word in text.split(' ')) {
            val t = if (line.isEmpty()) word else "$line $word"
            if (p.measureText(t) <= width || line.isEmpty()) line = t else { out += line; line = word }
        }
        if (line.isNotEmpty()) out += line
        return out
    }
    private fun fit(s: String, p: Paint, width: Float): String {
        if (p.measureText(s) <= width) return s
        var t = s; while (t.isNotEmpty() && p.measureText("$t...") > width) t = t.dropLast(1); return "$t..."
    }

    /** Same ring as the launcher icon: purple + teal arcs, dot in the ink colour for a white page. */
    private fun mark(c: Canvas, cx: Float, cy: Float, r: Float) {
        val stroke = r * 9f / 26f
        val rect = RectF(cx - r, cy - r, cx + r, cy + r)
        fun p(col: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND; color = col }
        c.drawArc(rect, -70f, 220f, false, p(ACCENT)); c.drawArc(rect, 180f, 80f, false, p(TEAL))
        c.drawCircle(cx, cy, r * 6f / 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK })
    }

    fun write(doc: ReportDoc, out: OutputStream) {
        val pdf = PdfDocument(); val g = Pager(pdf); val cw = W - 2 * M
        g.next()
        mark(g.canvas, M + 9f, M + 9f, 8f)
        g.canvas.drawText(doc.title, M + 26f, M + 13f, paint(11.5f, INK, "sans-serif-medium"))
        g.canvas.drawText(doc.subtitle, W - M, M + 13f, paint(9f, GRAY, align = Paint.Align.RIGHT))
        g.y = M + 36f

        for (b in doc.blocks) when (b) {
            is Block.Hero -> {
                g.need(120f); g.y += 34f
                g.canvas.drawText(b.label.uppercase(), M, g.y, paint(7.5f, GRAY, "sans-serif-medium", spacing = 0.16f)); g.y += 50f
                g.canvas.drawText(b.value, M, g.y, paint(50f, INK, "sans-serif-light", spacing = -0.03f)); g.y += 22f
                b.note?.let { g.canvas.drawText(it, M, g.y, paint(10f, GRAY)); g.y += 16f }
                g.y += 8f
            }
            is Block.Stats -> {
                g.need(56f); g.y += 14f
                val colW = cw / b.items.size
                b.items.forEachIndexed { i, (k, v) ->
                    g.canvas.drawText(k, M + i * colW, g.y + 9f, paint(8.5f, GRAY))
                    g.canvas.drawText(v, M + i * colW, g.y + 30f, paint(15f, INK, "sans-serif-medium"))
                }
                g.y += 44f
            }
            is Block.H -> {
                g.need(64f); g.y += 28f; g.canvas.drawLine(M, g.y, W - M, g.y, hair); g.y += 22f
                g.canvas.drawText(b.text.uppercase(), M, g.y, paint(7.5f, GRAY, "sans-serif-medium", spacing = 0.16f)); g.y += 20f
            }
            is Block.P -> { val p = paint(9f, GRAY); for (l in wrap(b.text, p, cw)) { g.need(13f); g.canvas.drawText(l, M, g.y + 9f, p); g.y += 13f }; g.y += 8f }
            is Block.Bullets -> { val p = paint(9.5f); for (item in b.items) { for (l in wrap(item, p, cw)) { g.need(14f); g.canvas.drawText(l, M, g.y + 10f, p); g.y += 14f }; g.y += 6f }; g.y += 4f }
            is Block.T -> table(g, b, cw)
            is Block.Bars -> bars(g, b, cw)
        }
        g.finish()
        pdf.writeTo(out); pdf.close()
    }

    private fun table(g: Pager, b: Block.T, cw: Float) {
        val t = b.table; val rows = b.table.display(b.maxRows)
        val firstText = t.cols.indexOfFirst { it.type == ColType.TEXT }
        val weights = t.cols.mapIndexed { i, c -> when { c.type != ColType.TEXT -> 1f; i == firstText -> 2.4f; else -> 1.6f } }
        val total = weights.sum(); val widths = weights.map { it / total * cw }
        val xs = widths.runningFold(M) { a, w -> a + w }
        val head = paint(7f, GRAY, "sans-serif-medium", spacing = 0.12f); val body = paint(9.5f); val bodyR = paint(9.5f, align = Paint.Align.RIGHT)
        fun header() {
            g.need(40f)
            t.cols.forEachIndexed { i, c ->
                if (c.type == ColType.TEXT) g.canvas.drawText(fit(c.title.uppercase(), head, widths[i] - 6), xs[i], g.y + 8f, head)
                else g.canvas.drawText(c.title.uppercase(), xs[i + 1], g.y + 8f, paint(7f, GRAY, "sans-serif-medium", Paint.Align.RIGHT, 0.12f))
            }
            g.y += 14f; g.canvas.drawLine(M, g.y, W - M, g.y, hair); g.y += 2f
        }
        header()
        for (r in rows) {
            if (g.y + 20f > H - M - 20) { g.need(10_000f); header() }
            t.cols.forEachIndexed { i, c ->
                if (c.type == ColType.TEXT) g.canvas.drawText(fit(r[i], body, widths[i] - 8), xs[i], g.y + 14f, body)
                else g.canvas.drawText(r[i], xs[i + 1], g.y + 14f, bodyR)
            }
            g.canvas.drawLine(M, g.y + 20f, W - M, g.y + 20f, hair); g.y += 20f
        }
        b.note?.let { g.need(14f); g.canvas.drawText(fit(it, paint(8f, GRAY), cw), M, g.y + 14f, paint(8f, GRAY)); g.y += 18f }
        g.y += 10f
    }

    private fun bars(g: Pager, b: Block.Bars, cw: Float) {
        g.need(44f); g.y += 10f
        g.canvas.drawText(b.title, M, g.y + 9f, paint(8.5f, GRAY)); g.y += 20f
        val max = (b.values.maxOrNull() ?: 1L).coerceAtLeast(1); val lw = 112f; val bar = cw - lw - 62f
        val lp = paint(9f); val vp = paint(8.5f, GRAY); val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ACCENT }
        b.labels.forEachIndexed { i, l ->
            g.need(18f)
            g.canvas.drawText(fit(l, lp, lw - 6), M, g.y + 10f, lp)
            val w = (bar * b.values[i] / max).coerceAtLeast(if (b.values[i] > 0) 2f else 0f)
            g.canvas.drawRoundRect(RectF(M + lw, g.y + 5f, M + lw + w, g.y + 9.5f), 2f, 2f, fill)
            g.canvas.drawText(Fmt.seconds(b.values[i]), M + lw + w + 6f, g.y + 10f, vp); g.y += 18f
        }
        g.y += 10f
    }
}
