package com.screensense.compare

import com.screensense.domain.ProductivityType
import com.screensense.export.SessionRow
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DayCompareTest {
    private val zone = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 12, 14); private val y = today.minusDays(1)
    private fun ms(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()
    private fun s(d: LocalDate, h1: Int, m1: Int, h2: Int, m2: Int, pkg: String = "a") = SessionRow(pkg, pkg, ms(d, h1, m1), ms(d, h2, m2), false)
    private fun cmp(sessions: List<SessionRow>, h: Int, m: Int = 0, type: (String) -> ProductivityType = { ProductivityType.NEUTRAL }) =
        DayCompare.compute(sessions, type, today, ms(today, h, m), zone)

    @Test fun windowsUseTheSameTimeOfDay() {
        val c = cmp(listOf(s(today, 9, 0, 11, 0), s(y, 9, 0, 10, 0), s(y, 15, 0, 16, 0)), 12)
        assertEquals(2 * 3_600_000L, c.today.screenMs); assertEquals(3_600_000L, c.yesterdaySame.screenMs); assertEquals(2 * 3_600_000L, c.yesterdayFull.screenMs)
        assertEquals(1, c.today.opens); assertEquals(1, c.yesterdaySame.opens); assertEquals(2, c.yesterdayFull.opens)
        assertEquals("12:00", c.clock)
    }
    @Test fun sessionCrossingMidnightIsSplitButOpenedOnce() {
        val c = cmp(listOf(SessionRow("a", "a", ms(y, 23), ms(today, 1), false)), 12)
        assertEquals(3_600_000L, c.yesterdayFull.screenMs); assertEquals(3_600_000L, c.today.screenMs)
        assertEquals(1, c.yesterdayFull.opens); assertEquals(0, c.today.opens)
    }
    @Test fun productiveAndDistractingAreSplitByAppType() {
        val type = { p: String -> when (p) { "work" -> ProductivityType.PRODUCTIVE; "feed" -> ProductivityType.DISTRACTING; else -> ProductivityType.NEUTRAL } }
        val c = cmp(listOf(s(today, 9, 0, 10, 0, "work"), s(today, 10, 0, 10, 30, "feed"), s(today, 11, 0, 11, 10, "misc")), 12, type = type)
        assertEquals(3_600_000L, c.today.productiveMs); assertEquals(1_800_000L, c.today.distractingMs); assertEquals(5_400_000L + 600_000L, c.today.screenMs)
        assertEquals(3_600_000.0 / 6_000_000.0, c.today.productiveShare!!, 1e-9)
    }
    @Test fun tinyWindowsHaveNoProductiveShare() {
        assertNull(cmp(listOf(s(today, 9, 0, 9, 5)), 12).today.productiveShare)
    }
}
