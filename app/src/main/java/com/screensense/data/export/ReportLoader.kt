package com.screensense.data.export

import android.content.Context
import com.screensense.data.local.ScreenSenseDatabase
import com.screensense.data.usage.UsageCollector
import com.screensense.export.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** Reads only local Room data (after a best-effort refresh of the newest usage) and builds the ReportData. */
@Singleton
class ReportLoader @Inject constructor(
    @ApplicationContext private val ctx: Context, private val db: ScreenSenseDatabase, private val collector: UsageCollector,
) {
    suspend fun load(config: ExportConfig, refresh: Boolean = true): ReportData {
        if (refresh) runCatching { collector.collectRecent(2) }          // skipped automatically without usage access
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val first = db.appUsageDao().minDate()?.let(LocalDate::parse)
        val range = Periods.resolve(config.period, today, config.customStart, config.customEnd, first)
        val prevRange = Periods.previousOf(config.period, range)
        fun ms(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
        val apps = db.appUsageDao().range(range.start.toString(), range.end.toString())
        val summaries = db.dailySummaryDao().range(range.start.toString(), range.end.toString())
        val ignored = db.appFilterDao().getAll().filter { it.ignored }.map { it.packageName }.toSet()
        val sessions = db.sessionDao().between(ms(range.start), ms(range.end.plusDays(1))).filter { it.packageName !in ignored }
        val prev = prevRange?.let { db.dailySummaryDao().range(it.start.toString(), it.end.toString()) } ?: emptyList()
        val overrides = db.appCategoryDao().getAll().associateBy { it.packageName }
        val version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "unknown"
        return ReportBuilder.build(range, prevRange, apps, summaries, sessions, overrides, prev, zone, Instant.now(), version, config.includeRecommendations)
    }
}
