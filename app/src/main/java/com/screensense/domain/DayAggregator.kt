package com.screensense.domain

import com.screensense.data.local.entity.*
import java.time.LocalDate

/** Builds one day's per-app rows and summary from STORED sessions, skipping apps the user (or auto-detection) excluded. */
object DayAggregator {
    fun aggregate(
        date: LocalDate, stored: List<UsageSessionEntity>, ignored: Set<String>, names: Map<String, String>,
        defaultCategory: Map<String, String>, overrides: Map<String, AppCategoryEntity>,
    ): Pair<List<AppUsageEntity>, DailySummaryEntity> {
        val visible = stored.filter { it.packageName !in ignored }
        val perApp = UsageAggregator.perApp(visible.map { Session(it.packageName, it.startTime, it.endTime, it.isEstimated) })
        val dateStr = date.toString()
        val rows = perApp.values.map { a ->
            val cat = overrides[a.pkg]?.category ?: defaultCategory[a.pkg] ?: AppCategory.OTHER.label
            AppUsageEntity(packageName = a.pkg, appName = names[a.pkg] ?: a.pkg, category = cat, usageDate = dateStr,
                totalDuration = a.totalMs, launchCount = a.launches, firstUsed = a.firstUsed, lastUsed = a.lastUsed)
        }
        fun type(r: AppUsageEntity) = overrides[r.packageName]?.productivityType ?: ProductivityType.defaultFor(AppCategory.fromLabel(r.category)).name
        val summary = DailySummaryEntity(
            date = dateStr, totalScreenTime = rows.sumOf { it.totalDuration },
            productiveTime = rows.filter { type(it) == ProductivityType.PRODUCTIVE.name }.sumOf { it.totalDuration },
            entertainmentTime = rows.filter { it.category == AppCategory.ENTERTAINMENT.label || it.category == AppCategory.GAMING.label }.sumOf { it.totalDuration },
            appLaunchCount = rows.sumOf { it.launchCount }, sessionCount = visible.size,
        )
        return rows to summary
    }
}
