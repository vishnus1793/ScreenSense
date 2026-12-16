package com.screensense.calibration

import com.screensense.data.local.entity.AppCategoryEntity
import com.screensense.data.local.entity.UsageSessionEntity
import com.screensense.domain.DayAggregator
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CalibrationTest {
    private val day = LocalDate.of(2026, 12, 14)
    private fun sess(pkg: String, start: Long, secs: Long) = UsageSessionEntity(packageName = pkg, startTime = start, endTime = start + secs * 1000, duration = secs * 1000, isEstimated = false)

    @Test fun pieLauncherPatternIsFlagged() {                       // 280 sessions, 42 min total (~9s each), one day
        assertTrue(CalibrationAdvisor.looksLikeHelper(280, 1, 42 * 60_000L))
    }
    @Test fun normalHeavyAppsAreNotFlagged() {
        assertFalse(CalibrationAdvisor.looksLikeHelper(30, 1, 60 * 60_000L))      // 30 opens, 2 min each
        assertFalse(CalibrationAdvisor.looksLikeHelper(150, 1, 150 * 60_000L))    // many opens but 1 min each
        assertFalse(CalibrationAdvisor.looksLikeHelper(0, 0, 0))
    }

    @Test fun ignoredAppsAreRemovedFromEveryTotal() {
        val stored = (0 until 20).map { sess("com.pie", it * 60_000L, 9) } + listOf(sess("com.docs", 3_600_000L, 600), sess("com.chat", 7_200_000L, 300))
        val names = mapOf("com.pie" to "Pie Launcher", "com.docs" to "Docs", "com.chat" to "Chat")
        val cats = mapOf("com.pie" to "Utilities", "com.docs" to "Productivity", "com.chat" to "Communication")
        val all = DayAggregator.aggregate(day, stored, emptySet(), names, cats, emptyMap())
        val filtered = DayAggregator.aggregate(day, stored, setOf("com.pie"), names, cats, emptyMap())
        assertEquals(22, all.second.sessionCount); assertEquals(22, all.second.appLaunchCount)
        assertEquals(2, filtered.second.sessionCount); assertEquals(2, filtered.second.appLaunchCount)
        assertEquals((600 + 300) * 1000L, filtered.second.totalScreenTime)
        assertEquals(600_000L, filtered.second.productiveTime)                      // Docs defaults to productive
        assertEquals(listOf("com.docs", "com.chat").toSet(), filtered.first.map { it.packageName }.toSet())
        assertEquals(all.second.totalScreenTime - 20 * 9_000L, filtered.second.totalScreenTime)   // un-ignoring brings it back
    }

    @Test fun userCategoryOverrideStillApplies() {
        val stored = listOf(sess("com.x", 0, 600))
        val r = DayAggregator.aggregate(day, stored, emptySet(), mapOf("com.x" to "X"), mapOf("com.x" to "Other"),
            mapOf("com.x" to AppCategoryEntity("com.x", "Productivity", "PRODUCTIVE")))
        assertEquals("Productivity", r.first.single().category); assertEquals(600_000L, r.second.productiveTime)
    }

    @Test fun everythingIgnoredGivesAnEmptyDay() {
        val r = DayAggregator.aggregate(day, listOf(sess("com.pie", 0, 9)), setOf("com.pie"), emptyMap(), emptyMap(), emptyMap())
        assertTrue(r.first.isEmpty()); assertEquals(0L, r.second.totalScreenTime)
    }
}
