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
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

/**
 * Reads UsageEvents for whole local days and rewrites that day's rows in ONE transaction.
 * Re-running a day is idempotent (delete + insert + unique indexes) so no duplicates.
 * Data is collected on demand / periodically from Android's own history, not in real time.
 */
@Singleton
class UsageCollector @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val db: ScreenSenseDatabase,
    private val access: UsageAccessChecker,
    private val classifier: CategoryClassifier,
) {
    private val ignored = setOf("com.android.systemui")

    /** Collect [days] local days ending today (today is partial, up to "now"). */
    suspend fun collectRecent(days: Int) {
        if (!access.hasAccess()) return
        val today = LocalDate.now()
        for (i in (days - 1) downTo 0) collectDay(today.minusDays(i.toLong()))
    }

    suspend fun collectDay(date: LocalDate, nowMs: Long = System.currentTimeMillis()) = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()           // follows timezone changes; DST-safe day bounds
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        if (start >= nowMs) return@withContext
        val end = min(dayEnd, nowMs)

        val sessions = SessionBuilder.build(readEvents(start, end), start, end)
            .filter { it.pkg != ctx.packageName && it.pkg !in ignored }
        val perApp = UsageAggregator.perApp(sessions)
        val overrides = db.appCategoryDao().getAll().associateBy { it.packageName }
        val dateStr = date.toString()

        val appRows = perApp.values.map { a ->
            val ov = overrides[a.pkg]
            val cat = ov?.category ?: classifier.classify(a.pkg).label
            AppUsageEntity(packageName = a.pkg, appName = label(a.pkg), category = cat, usageDate = dateStr,
                totalDuration = a.totalMs, launchCount = a.launches, firstUsed = a.firstUsed, lastUsed = a.lastUsed)
        }
        fun type(row: AppUsageEntity) = overrides[row.packageName]?.productivityType
            ?: ProductivityType.defaultFor(AppCategory.fromLabel(row.category)).name

        val summary = DailySummaryEntity(
            date = dateStr,
            totalScreenTime = appRows.sumOf { it.totalDuration },
            productiveTime = appRows.filter { type(it) == ProductivityType.PRODUCTIVE.name }.sumOf { it.totalDuration },
            // "Entertainment" = Entertainment + Gaming categories. Social is tracked separately later.
            entertainmentTime = appRows.filter { it.category == AppCategory.ENTERTAINMENT.label || it.category == AppCategory.GAMING.label }
                .sumOf { it.totalDuration },
            appLaunchCount = appRows.sumOf { it.launchCount },
            sessionCount = sessions.size,
        )
        db.withTransaction {
            db.sessionDao().deleteBetween(start, dayEnd)
            db.sessionDao().insertAll(sessions.map {
                UsageSessionEntity(packageName = it.pkg, startTime = it.start, endTime = it.end, duration = it.duration, isEstimated = it.estimated)
            })
            db.appUsageDao().deleteForDate(dateStr)
            db.appUsageDao().insertAll(appRows)
            db.dailySummaryDao().upsert(summary)
        }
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

    /** Falls back to the last stored name (or package) for uninstalled apps. */
    private suspend fun label(pkg: String): String = try {
        val pm = ctx.packageManager
        pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString()
    } catch (e: PackageManager.NameNotFoundException) {
        db.appUsageDao().lastKnownName(pkg) ?: pkg
    }
}
