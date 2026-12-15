package com.screensense

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.screensense.data.export.PdfWriter
import com.screensense.export.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PdfExportTest {
    @Test fun generatesValidMultiPagePdf() {
        val t = Table("t", "T", listOf(Col("n", "Name", ColType.TEXT), Col("d", "Time", ColType.DURATION)), (1..200).map { listOf("App $it", it * 60L) })
        val doc = ReportDoc("ScreenSense Report", "2026-12-01 to 2026-12-14", listOf(
            Block.Hero("Screen time", "3h 20m", "12% less per day than the previous period"), Block.Stats(listOf("Productive" to "1h", "Distracting" to "2h", "Opens" to "40", "Per day" to "1h")),
            Block.H("Applications"), Block.P("Hello. ".repeat(100)), Block.T(t), Block.Bars("Chart", listOf("A", "B"), listOf(120L, 60L)), Block.Bullets(listOf("One", "Two"))))
        val f = File.createTempFile("report", ".pdf")
        f.outputStream().use { PdfWriter.write(doc, it) }
        assertNull(Validator.validate(ExportFormat.PDF, f))
        assertTrue(f.length() > 2_000)
        f.delete()
    }
}
