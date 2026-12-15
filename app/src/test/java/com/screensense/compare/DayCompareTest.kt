package com.screensense.compare

import com.screensense.export.SessionRow
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DayCompareTest {
    private val zone = ZoneId.of("UTC")
    private val today = LocalDate.of(2026, 12, 14)
    private fun ms(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()
    private fun s(d: LocalDate, h1: Int, m1: Int, h2: Int, m2: Int) = SessionRow("a", "A", ms(d, h1, m1), ms(d, h2, m2), false)
    private val y = today.minusDays(1); private val b = today.minusDays(2)

    @Test fun likeForLikeUsesSameTimeOfDay() {
        val sessions = listOf(s(today, 9, 0, 11, 0), s(y, 9, 0, 10, 0), s(y, 15, 0, 16, 0), s(b, 10, 0, 14, 0))
        val c = DayCompare.compute(sessions, today, ms(today, 12), zone)
        assertEquals(2 * 3_600_000L, c.todaySoFarMs)
        assertEquals(3_600_000L, c.yesterdaySameTimeMs)            // the 15:00 session is after "now" yesterday
        assertEquals(2 * 3_600_000L, c.yesterdayFullMs)
        assertEquals(1.0, c.likeForLike!!, 1e-9)                    // +100%
        assertEquals(0.0, c.vsYesterdayFull!!, 1e-9)                // equal to the whole of yesterday
        assertEquals(-0.5, c.yesterdayVsDayBefore!!, 1e-9)          // 2h vs 4h
    }

    @Test fun tinyBaseGivesNoPercentage() {
        val c = DayCompare.compute(listOf(s(today, 9, 0, 10, 0), s(y, 9, 0, 9, 0).copy(end = ms(y, 9) + 30_000)), today, ms(today, 12), zone)
        assertNull(c.likeForLike); assertNull(c.vsYesterdayFull); assertNull(c.yesterdayVsDayBefore)
    }

    @Test fun justAfterMidnightIsNotCompared() {
        val c = DayCompare.compute(listOf(s(y, 0, 0, 2, 0)), today, ms(today, 0, 5), zone)
        assertNull(c.likeForLike)
    }

    @Test fun sessionCrossingMidnightIsSplitBetweenDays() {
        val c = DayCompare.compute(listOf(SessionRow("a", "A", ms(y, 23), ms(today, 1), false)), today, ms(today, 12), zone)
        assertEquals(3_600_000L, c.yesterdayFullMs); assertEquals(3_600_000L, c.todaySoFarMs)
    }

    @Test fun decreaseIsNegative() {
        val c = DayCompare.compute(listOf(s(today, 9, 0, 9, 30), s(y, 9, 0, 10, 0)), today, ms(today, 12), zone)
        assertEquals(-0.5, c.likeForLike!!, 1e-9)
    }
}
