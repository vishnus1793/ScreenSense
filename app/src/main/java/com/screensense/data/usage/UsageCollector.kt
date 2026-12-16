package com.screensense.data.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.room.withTransaction
import com.screensense.data.local.ScreenSenseDatabase
import com.screensense.data.local.entity.*
import com.screensense.domain.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

/**
 * Two steps per day, both in one transaction:
 *  1. store EVERY session Android reports (except this app), replacing that day's rows (idempotent, no duplicates);
 *  2. aggregate app / daily rows from the stored sessions, skipping apps the user excluded in Calibrate.
 * Because raw sessions are kept, excluding or re-including an app can be recalculated for the whole history
 * without Android's short-lived event log.
 */
@Singleton
class UsageCollector @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val db: ScreenSenseDatabase,
    private val access: UsageAccessChecker,
    private val classifier: CategoryClassifier,
    private val detector: SystemAppDetector,
) {
    suspend fun collectRecent(days: Int) {
        if (!access.hasAccess()) return
        seedAutoFilters()
        val today = LocalDate.now()
        for (i in (days - 1) downTo 0) collectDay(today.minusDays(i.toLong()))
    }

    /** Launchers, keyboards and system UI start out excluded. Existing rows (user choices) are never overwritten. */
    private suspend fun seedAutoFilters() {
        db.appFilterDao().insertIfAbsent(withContext(Dispatchers.IO) { detector.detect() }.map { AppFilterEntity(it, ignored = true, auto = true) })
    }

    suspend fun collectDay(date: LocalDate, nowMs: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        if (start >= nowMs) return@withContext
        val end = min(dayEnd, nowMs)
        val sessions = SessionBuilder.build(readEvents(start, end), start, end).filter { it.pkg != ctx.packageName }
        db.withTransaction {
            db.sessionDao().deleteBetween(start, dayEnd)
            db.sessionDao().insertAll(sessions.map { UsageSessionEntity(packageName = it.pkg, startTime = it.start, endTime = it.end, duration = it.duration, isEstimated = it.estimated) })
            aggregateDay(date)
        }
    }

    /** Rebuild app + daily rows for one day from stored sessions with the current filters. Call inside a transaction. */
    private suspend fun aggregateDay(date: LocalDate) {
        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val stored = db.sessionDao().between(start, dayEnd)
        val ignored = db.appFilterDao().getAll().filter { it.ignored }.map { it.packageName }.toSet()
        val pkgs = stored.map { it.packageName }.filter { it !in ignored }.distinct()
        val names = pkgs.associateWith { label(it) }
        val cats = pkgs.associateWith { classifier.classify(it).label }
        val overrides = db.appCategoryDao().getAll().associateBy { it.packageName }
        val (rows, summary) = DayAggregator.aggregate(date, stored, ignored, names, cats, overrides)
        db.appUsageDao().deleteForDate(date.toString())
        db.appUsageDao().insertAll(rows)
        db.dailySummaryDao().upsert(summary)
    }

    /** After the user changes what counts: recompute every stored day. */
    suspend fun recalculateAll() = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val first = db.sessionDao().minStart() ?: return@withContext
        val last = db.sessionDao().maxStart() ?: return@withContext
        var d = Instant.ofEpochMilli(first).atZone(zone).toLocalDate()
        val lastDay = Instant.ofEpochMilli(last).atZone(zone).toLocalDate()
        while (!d.isAfter(lastDay)) { val day = d; db.withTransaction { aggregateDay(day) }; d = d.plusDays(1) }
    }

    private fun readEvents(from: Long, to: Long): List<RawEvent> {
        val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val q = usm.queryEvents(from, to)
        val e = UsageEvents.Event()
        val out = ArrayList<RawEvent>()
        while (q.hasNextEvent()) {
            q.getNextEvent(e)
            val type = when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> RawType.RESUMED
                UsageEvents.Event.ACTIVITY_PAUSED -> RawType.PAUSED
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> RawType.SCREEN_OFF
                UsageEvents.Event.DEVICE_SHUTDOWN -> RawType.SHUTDOWN
                else -> continue
            }
            out += RawEvent(e.packageName ?: "", type, e.timeStamp)
        }
        return out
    }

    /** Falls back to the last stored name (or the package) for uninstalled apps. */
    suspend fun label(pkg: String): String = try {
        val pm = ctx.packageManager
        pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString()
    } catch (e: PackageManager.NameNotFoundException) { db.appUsageDao().lastKnownName(pkg) ?: pkg }
}
