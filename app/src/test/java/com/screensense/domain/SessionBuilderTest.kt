package com.screensense.domain

import org.junit.Assert.*
import org.junit.Test

class SessionBuilderTest {
    private val ws = 0L
    private val we = 100_000L
    private fun r(p: String, t: Long) = RawEvent(p, RawType.RESUMED, t)
    private fun p(pkg: String, t: Long) = RawEvent(pkg, RawType.PAUSED, t)

    @Test fun simpleSession() {
        val s = SessionBuilder.build(listOf(r("a", 10_000), p("a", 30_000)), ws, we)
        assertEquals(1, s.size); assertEquals(20_000, s[0].duration); assertFalse(s[0].estimated)
    }
    @Test fun openAtMidnightStart_isClippedAndEstimated() {
        val s = SessionBuilder.build(listOf(p("a", 5_000)), ws, we)
        assertEquals(5_000, s.single().duration); assertTrue(s.single().estimated)
    }
    @Test fun stillOpenAtWindowEnd_isClippedAndEstimated() {
        val s = SessionBuilder.build(listOf(r("a", 90_000)), ws, we)
        assertEquals(10_000, s.single().duration); assertTrue(s.single().estimated)
    }
    @Test fun duplicateResumeIgnored() {
        val s = SessionBuilder.build(listOf(r("a", 1_000), r("a", 2_000), p("a", 10_000)), ws, we)
        assertEquals(9_000, s.single().duration)
    }
    @Test fun missingPauseClosedAtNextResume() {
        val s = SessionBuilder.build(listOf(r("a", 1_000), r("b", 5_000), p("b", 8_000)), ws, we)
        assertEquals(2, s.size); assertEquals(4_000, s[0].duration); assertTrue(s[0].estimated)
    }
    @Test fun activitySwitchInsideSameAppIsOneLaunch() {
        val s = SessionBuilder.build(listOf(r("a", 1_000), p("a", 5_000), r("a", 5_500), p("a", 9_000)), ws, we)
        assertEquals(1, s.size); assertEquals(8_000, s[0].duration)
    }
    @Test fun screenOffClosesSession() {
        val s = SessionBuilder.build(listOf(r("a", 1_000), RawEvent("", RawType.SCREEN_OFF, 4_000)), ws, we)
        assertEquals(3_000, s.single().duration); assertFalse(s.single().estimated)
    }
    @Test fun aggregateCountsLaunches() {
        val s = SessionBuilder.build(listOf(r("a", 1_000), p("a", 3_000), r("b", 10_000), p("b", 12_000), r("a", 20_000), p("a", 25_000)), ws, we)
        val agg = UsageAggregator.perApp(s)
        assertEquals(2, agg["a"]!!.launches); assertEquals(7_000, agg["a"]!!.totalMs)
    }
}
