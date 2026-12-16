package com.screensense.persona

import com.screensense.data.local.entity.*
import com.screensense.export.DateRange
import com.screensense.export.ReportBuilder
import com.screensense.export.ReportData
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class PersonaTest {
    private val zone = ZoneId.of("UTC")
    private val start = LocalDate.of(2026, 12, 1)
    private fun ms(d: LocalDate, h: Int, m: Int = 0) = d.atTime(h, m).atZone(zone).toInstant().toEpochMilli()

    /** One app per spec per day; each (pkg, category, minutes, opens, startHour) becomes a usage row and a session. */
    private data class Spec(val pkg: String, val cat: String, val minutes: Int, val opens: Int, val hour: Int)

    private fun report(days: Int, specs: List<Spec>): ReportData {
        val apps = mutableListOf<AppUsageEntity>(); val sums = mutableListOf<DailySummaryEntity>(); val sess = mutableListOf<UsageSessionEntity>()
        for (i in 0 until days) {
            val d = start.plusDays(i.toLong())
            specs.forEach { s ->
                val dur = s.minutes * 60_000L
                apps += AppUsageEntity(packageName = s.pkg, appName = s.pkg, category = s.cat, usageDate = d.toString(), totalDuration = dur, launchCount = s.opens, firstUsed = ms(d, s.hour), lastUsed = ms(d, s.hour) + dur)
                sess += UsageSessionEntity(packageName = s.pkg, startTime = ms(d, s.hour), endTime = ms(d, s.hour) + dur, duration = dur, isEstimated = false)
            }
            sums += DailySummaryEntity(date = d.toString(), totalScreenTime = specs.sumOf { it.minutes } * 60_000L, productiveTime = 0, entertainmentTime = 0,
                appLaunchCount = specs.sumOf { it.opens }, sessionCount = specs.sumOf { it.opens })
        }
        val range = DateRange(start, start.plusDays(days - 1L))
        return ReportBuilder.build(range, null, apps, sums, sess, emptyMap(), emptyList(), zone, Instant.parse("2026-12-14T00:00:00Z"), "t", false)
    }

    @Test fun noDataGivesNoPersona() {
        assertNull(PersonaEngine.analyze(report(0, emptyList())))
    }

    @Test fun lateNightUsageIsNightOwl() {
        val p = PersonaEngine.analyze(report(5, listOf(Spec("com.a", "Other", 90, 3, 23))))!!
        assertEquals(Archetype.NIGHT_OWL, p.primary)
        assertTrue(p.whyThis.any { it.contains("%") })
        assertTrue(p.traits.first { it.name.startsWith("Night") }.score!! >= 90)
    }

    @Test fun socialHeavyUsageIsSocialButterfly() {
        val p = PersonaEngine.analyze(report(5, listOf(Spec("com.insta", "Social Media", 100, 30, 14), Spec("com.wa", "Communication", 40, 20, 15), Spec("com.x", "Other", 20, 2, 13))))!!
        assertEquals(Archetype.SOCIAL, p.primary)
    }

    @Test fun gamingHeavyUsageIsGamer() {
        val p = PersonaEngine.analyze(report(5, listOf(Spec("com.game", "Gaming", 120, 3, 16), Spec("com.x", "Other", 30, 3, 10))))!!
        assertEquals(Archetype.GAMER, p.primary)
    }

    @Test fun confidenceGrowsWithDays() {
        val specs = listOf(Spec("com.a", "Other", 60, 5, 14))
        assertEquals(Confidence.LOW, PersonaEngine.analyze(report(2, specs))!!.confidence)
        assertEquals(Confidence.MEDIUM, PersonaEngine.analyze(report(5, specs))!!.confidence)
        assertEquals(Confidence.HIGH, PersonaEngine.analyze(report(8, specs))!!.confidence)
    }

    @Test fun traitsAreBoundedAndEveryTraitHasEvidence() {
        val p = PersonaEngine.analyze(report(7, listOf(Spec("com.a", "Social Media", 50, 12, 9), Spec("com.b", "Productivity", 40, 4, 11))))!!
        assertEquals(6, p.traits.size)
        p.traits.forEach { assertTrue(it.score == null || it.score in 0..100); assertTrue(it.evidence.isNotBlank()) }
        assertTrue(p.fitPercent in 0..100)
    }

    @Test fun funFactsOnlyUseMeasuredNumbers() {
        val p = PersonaEngine.analyze(report(7, listOf(Spec("com.a", "Other", 60, 6, 20))))!!
        assertTrue(p.funFacts.any { it.contains("every") })
        assertTrue(p.funFacts.any { it.contains("projection") })
        assertTrue(PersonaEngine.DISCLAIMER.contains("not a psychological test"))
    }

    @Test fun everyTypeIsListedWithItsRuleAndYourNumbers() {
        val p = PersonaEngine.analyze(report(7, listOf(Spec("com.insta", "Social Media", 100, 30, 14), Spec("com.x", "Other", 20, 2, 13))))!!
        assertEquals(Archetype.entries.size, p.types.size)
        assertEquals(Archetype.entries.toSet(), p.types.map { it.archetype }.toSet())
        assertEquals(1, p.types.count { it.isPrimary }); assertEquals(p.primary, p.types.first { it.isPrimary }.archetype)
        assertEquals(p.types.sortedByDescending { it.fitPercent }.map { it.fitPercent }, p.types.map { it.fitPercent })      // best match first
        p.types.forEach { assertTrue(it.fitPercent in 0..100); assertTrue(it.yours.isNotBlank()); assertTrue(it.archetype.rule.isNotBlank()) }
        assertEquals(p.fitPercent, p.types.first { it.isPrimary }.fitPercent)
    }
}
