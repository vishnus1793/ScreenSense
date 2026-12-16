package com.screensense.compare

import org.junit.Assert.*
import org.junit.Test

class CompareViewTest {
    private val m = "\u2212"
    private fun w(min: Long, opens: Int, prodMin: Long = 0, distMin: Long = 0) = DayWindow(min * 60_000, opens, prodMin * 60_000, distMin * 60_000)
    private fun c(today: DayWindow, same: DayWindow, full: DayWindow, elapsedMin: Long) = DayComparison(today, same, full, elapsedMin * 60_000)

    @Test fun fairComparisonShowsPercentagesAndShareInPoints() {
        val v = CompareViewBuilder.build(c(w(120, 40, 60, 30), w(100, 50, 40, 40), w(300, 90), 12 * 60), Basis.SAME_TIME)!!
        assertEquals("Screen time is 20% higher than yesterday at this time.", v.headline)
        assertEquals("+20%", v.rows[0].change.text); assertEquals("${m}20%", v.rows[1].change.text)          // opens 40 vs 50
        assertEquals("+50%", v.rows[2].change.text); assertEquals("${m}25%", v.rows[3].change.text)
        assertEquals("Productive share", v.rows[4].label); assertEquals("+10.0 pp", v.rows[4].change.text)  // 50% vs 40%
        assertNull(v.note); assertEquals("Both days, 00:00 to 12:00", v.basisLine)
    }
    @Test fun tinyYesterdayBaseGivesPlainDifferenceNotAPercentage() {
        val v = CompareViewBuilder.build(c(w(112, 280), w(4, 12), w(312, 90), 8 * 60 + 38), Basis.SAME_TIME)!!
        assertTrue(v.rows[0].change.suppressed); assertEquals("+1h 48m", v.rows[0].change.text)
        assertEquals("Screen time is 1h 48m higher than yesterday at this time.", v.headline)
        assertTrue(v.note!!.contains("too little for a fair percentage")); assertTrue(v.note!!.contains("08:38"))
        assertFalse(v.rows.any { it.label == "Productive share" })                                      // yesterday had under 10 minutes
    }
    @Test fun firstHourOfTheDayHasNoSameTimeView() {
        val cmp = c(w(20, 5), w(30, 6), w(300, 90), 30)
        assertNull(CompareViewBuilder.build(cmp, Basis.SAME_TIME))
        val full = CompareViewBuilder.build(cmp, Basis.FULL_DAY)!!
        assertTrue(full.headline.startsWith("Screen time so far is ")); assertTrue(full.note!!.contains("not like-for-like"))
    }
    @Test fun fullDayCompareUsesYesterdaysWholeDay() {
        val v = CompareViewBuilder.build(c(w(120, 40), w(100, 50), w(300, 90), 12 * 60), Basis.FULL_DAY)!!
        assertEquals("Screen time so far is ${60}% lower than all of yesterday.", v.headline); assertEquals("${m}60%", v.rows[0].change.text)
    }
}
