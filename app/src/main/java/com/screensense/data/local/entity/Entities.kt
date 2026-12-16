package com.screensense.data.local.entity

import androidx.room.*

/** All durations are stored in MILLISECONDS. Dates are ISO local dates (yyyy-MM-dd). */
@Entity(tableName = "app_usage",
    indices = [Index(value = ["packageName", "usageDate"], unique = true), Index("usageDate")])
data class AppUsageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String, val appName: String, val category: String,
    val usageDate: String, val totalDuration: Long, val launchCount: Int,
    val firstUsed: Long, val lastUsed: Long,
)

@Entity(tableName = "usage_session",
    indices = [Index(value = ["packageName", "startTime"], unique = true), Index("startTime")])
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String, val startTime: Long, val endTime: Long, val duration: Long,
    /** true when an end/start was inferred (missing event, midnight cut, still running) */
    val isEstimated: Boolean,
)

@Entity(tableName = "daily_summary", indices = [Index(value = ["date"], unique = true)])
data class DailySummaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, val totalScreenTime: Long, val productiveTime: Long,
    val entertainmentTime: Long, val appLaunchCount: Int, val sessionCount: Int,
)

@Entity(tableName = "insight", indices = [Index("generatedAt")])
data class InsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String, val description: String, val category: String,
    val generatedAt: Long, val priority: Int,
)

@Entity(tableName = "app_category")
data class AppCategoryEntity(
    @PrimaryKey val packageName: String,
    val category: String, val productivityType: String,
)

@Entity(tableName = "goal")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalType: String, val targetDuration: Long, val createdAt: Long, val isEnabled: Boolean,
)

@Entity(tableName = "export_record", indices = [Index("createdAt")])
data class ExportRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fileName: String, val format: String, val createdAt: Long,
    val periodStart: String, val periodEnd: String, val sizeBytes: Long,
    /** SUCCESS or FAILED */
    val status: String, val filePath: String,
    /** Resolved ExportConfig (fixed custom dates) so the export can be regenerated. */
    val configJson: String,
)

/** Which apps count towards screen time. `auto` = detected (launcher, keyboard...); user choices always win. */
@Entity(tableName = "app_filter")
data class AppFilterEntity(@PrimaryKey val packageName: String, val ignored: Boolean, val auto: Boolean)
