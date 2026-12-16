package com.screensense.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.screensense.data.local.dao.*
import com.screensense.data.local.entity.*

// Schema is exported to app/schemas. Add Migration objects here when bumping `version`.
@Database(
    entities = [AppUsageEntity::class, UsageSessionEntity::class, DailySummaryEntity::class,
        InsightEntity::class, AppCategoryEntity::class, GoalEntity::class, ExportRecordEntity::class, AppFilterEntity::class],
    version = 3, exportSchema = true,
)
abstract class ScreenSenseDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun appUsageDao(): AppUsageDao
    abstract fun dailySummaryDao(): DailySummaryDao
    abstract fun appCategoryDao(): AppCategoryDao
    abstract fun insightDao(): InsightDao
    abstract fun goalDao(): GoalDao
    abstract fun exportRecordDao(): ExportRecordDao
    abstract fun appFilterDao(): AppFilterDao
}
