package com.screensense.export

import com.screensense.data.local.entity.*
import com.screensense.domain.AppCategory
import com.screensense.domain.ProductivityType
import java.time.*
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.min

object ReportBuilder {
    fun build(
        range: DateRange, previousRange: DateRange?,
        appRows: List<AppUsageEntity>, summaries: List<DailySummaryEntity>, sessions: List<UsageSessionEntity>,
        overrides: Map<String, AppCategoryEntity>, prevSummaries: List<DailySummaryEntity>,
        zone: ZoneId, generatedAt: Instant, appVersion: String, includeRecommendations: Boolean,
    ): ReportData {
        val totalMs = appRows.sumOf { it.totalDuration }
        val apps = appRows.groupBy { it.packageName }.map { (pkg, rows) ->
            val latest = rows.maxBy { it.usageDate }
            val ov = overrides[pkg]
            val cat = AppCategory.fromLabel(ov?.category ?: latest.category)
            val prod = ov?.productivityType?.let { runCatching { ProductivityType.valueOf(it) }.getOrNull() } ?: ProductivityType.defaultFor(cat)
            val t = rows.sumOf { it.totalDuration }; val l = rows.sumOf { it.launchCount }
            AppStat(pkg, latest.appName, cat, prod, t, l, if (totalMs > 0) t.toDouble() / totalMs else 0.0,
                if (l > 0) t / l else 0L, rows.minOf { it.firstUsed }, rows.maxOf { it.lastUsed }, rows.map { it.usageDate }.distinct().size)
        }.sortedByDescending { it.totalMs }

        val daily = summaries.sortedBy { it.date }.map {
            DayStat(LocalDate.parse(it.date), it.totalScreenTime, it.productiveTime, it.entertainmentTime, it.appLaunchCount, it.sessionCount)
        }
        val totals = Totals(
            totalMs = totalMs,
            productiveMs = apps.filter { it.productivity == ProductivityType.PRODUCTIVE }.sumOf { it.totalMs },
            distractingMs = apps.filter { it.productivity == ProductivityType.DISTRACTING }.sumOf { it.totalMs },
            entertainmentMs = apps.filter { it.category == AppCategory.ENTERTAINMENT || it.category == AppCategory.GAMING }.sumOf { it.totalMs },
            launches = apps.sumOf { it.launches }, sessions = daily.sumOf { it.sessions }, daysWithData = daily.count { it.totalMs > 0 },
        )
        val previous = if (previousRange != null && prevSummaries.isNotEmpty()) Totals(
            prevSummaries.sumOf { it.totalScreenTime }, prevSummaries.sumOf { it.productiveTime }, 0L, prevSummaries.sumOf { it.entertainmentTime },
            prevSummaries.sumOf { it.appLaunchCount }, prevSummaries.sumOf { it.sessionCount }, prevSummaries.count { it.totalScreenTime > 0 },
        ) else null

        val names = apps.associate { it.pkg to it.name }
        val sessionRows = sessions.sortedBy { it.startTime }.map { SessionRow(it.packageName, names[it.packageName] ?: it.packageName, it.startTime, it.endTime, it.isEstimated) }
        val categories = apps.groupBy { it.category }.map { (c, l) ->
            val t = l.sumOf { it.totalMs }; CategoryStat(c, t, if (totalMs > 0) t.toDouble() / totalMs else 0.0)
        }.sortedByDescending { it.totalMs }

        val base = ReportData(
            range, previousRange, generatedAt, zone, appVersion, totals, previous, apps, categories, daily, sessionRows,
            hourly(sessionRows, zone),
            periods(daily) { "Week of " + it.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) },
            periods(daily) { YearMonth.from(it).toString() },
            ProductivityStat(
                totals.productiveMs,
                apps.filter { it.productivity == ProductivityType.NEUTRAL }.sumOf { it.totalMs },
                totals.distractingMs,
            ),
            emptyList(),
        )
        return base.copy(insights = InsightGenerator.generate(base, includeRecommendations))
    }

    /** Splits every session across the hour buckets it overlaps (local time, DST-safe). */
    fun hourly(sessions: List<SessionRow>, zone: ZoneId): List<HourStat> {
        val arr = LongArray(24)
        for (s in sessions) {
            var t = s.start
            while (t < s.end) {
                val z = Instant.ofEpochMilli(t).atZone(zone)
                val nextHour = z.truncatedTo(ChronoUnit.HOURS).plusHours(1).toInstant().toEpochMilli()
                val segEnd = min(nextHour, s.end)
                arr[z.hour] += segEnd - t
                t = segEnd
            }
        }
        return arr.mapIndexed { h, v -> HourStat(h, v) }
    }

    private fun periods(daily: List<DayStat>, keyOf: (LocalDate) -> String): List<PeriodStat> =
        daily.groupBy { keyOf(it.date) }.map { (k, l) ->
            val t = l.sumOf { it.totalMs }; val dd = l.count { it.totalMs > 0 }
            PeriodStat(k, dd, t, if (dd > 0) t / dd else 0L, l.sumOf { it.launches })
        }.sortedBy { it.label }
}

/** Deterministic, locally computed insights. Every sentence is backed by numbers in the report; no causal claims. */
object InsightGenerator {
    fun generate(d: ReportData, includeRecommendations: Boolean): List<Insight> {
        val t = d.totals
        if (t.totalMs <= 0) return listOf(Insight("No usage recorded", "No screen time was recorded for this period.", "summary", 1))
        val out = mutableListOf<Insight>()
        out += Insight("Total screen time",
            "You spent ${Fmt.duration(t.totalMs)} on your phone across ${t.daysWithData} day(s) with data, averaging ${Fmt.duration(t.avgDailyMs)} per day with data.", "summary", 90)

        d.apps.firstOrNull()?.let {
            out += Insight("Most used app", "${it.name} accounted for ${Fmt.percent(it.share)} of screen time (${Fmt.duration(it.totalMs)}, ${it.launches} launches).", "apps", 80)
        }
        d.categories.firstOrNull()?.let {
            out += Insight("Top category", "${it.category.label} was your largest category at ${Fmt.percent(it.share)} of screen time.", "apps", 60)
        }
        val hourTotal = d.hourly.sumOf { it.totalMs }
        if (hourTotal > 0) {
            val peak = d.hourly.maxBy { it.totalMs }
            out += Insight("Most active hour", String.format(java.util.Locale.US, "Your most active hour was %02d:00-%02d:00 with %s of usage.", peak.hour, (peak.hour + 1) % 24, Fmt.duration(peak.totalMs)), "time", 70)
        }
        val prev = d.previous
        if (prev != null && prev.daysWithData > 0 && t.daysWithData > 0 && prev.avgDailyMs > 0) {
            val pct = (t.avgDailyMs - prev.avgDailyMs).toDouble() / prev.avgDailyMs * 100
            val txt = if (kotlin.math.abs(pct) < 1) "about the same as" else String.format(java.util.Locale.US, "%.0f%% %s", kotlin.math.abs(pct), if (pct > 0) "higher than" else "lower than")
            out += Insight("Compared with the previous period",
                "Average daily screen time was $txt the previous period (${Fmt.duration(t.avgDailyMs)} vs ${Fmt.duration(prev.avgDailyMs)} per day with data).", "comparison", 85)
        }
        if (d.daily.count { it.totalMs > 0 } >= 2) {
            val withData = d.daily.filter { it.totalMs > 0 }
            val hi = withData.maxBy { it.totalMs }; val lo = withData.minBy { it.totalMs }
            out += Insight("Highest and lowest days", "Highest: ${hi.date} (${Fmt.duration(hi.totalMs)}). Lowest: ${lo.date} (${Fmt.duration(lo.totalMs)}).", "time", 50)
        }
        val lateShare = if (hourTotal > 0) d.hourly.filter { it.hour in 0..4 }.sumOf { it.totalMs }.toDouble() / hourTotal else 0.0
        if (lateShare >= 0.10) out += Insight("Late-night usage", "${Fmt.percent(lateShare)} of recorded usage happened between midnight and 5 AM.", "behavior", 75)
        d.sessions.maxByOrNull { it.durationMs }?.takeIf { it.durationMs >= 30 * 60_000 }?.let {
            out += Insight("Longest session", "Your longest continuous session was ${Fmt.duration(it.durationMs)} in ${it.appName} on ${Instant.ofEpochMilli(it.start).atZone(d.zone).toLocalDate()}.", "behavior", 55)
        }

        if (includeRecommendations) {
            val social = d.categories.firstOrNull { it.category == AppCategory.SOCIAL }
            if (social != null && social.share >= 0.25)
                out += Insight("Set a social media goal", "Social Media apps made up ${Fmt.percent(social.share)} of screen time. Consider setting a daily goal for them.", "recommendation", 40)
            if (lateShare >= 0.10)
                out += Insight("Reduce late-night use", "${Fmt.percent(lateShare)} of usage fell between midnight and 5 AM. Consider a wind-down time.", "recommendation", 39)
            d.apps.firstOrNull()?.takeIf { it.share >= 0.40 }?.let {
                out += Insight("Review your top app", "${it.name} took ${Fmt.percent(it.share)} of screen time. Consider reviewing how you use it.", "recommendation", 38)
            }
            d.sessions.maxByOrNull { it.durationMs }?.takeIf { it.durationMs >= 60 * 60_000 }?.let {
                out += Insight("Take breaks", "Your longest session lasted ${Fmt.duration(it.durationMs)}. Consider short breaks during long sessions.", "recommendation", 37)
            }
        }
        return out.sortedByDescending { it.priority }
    }
}
