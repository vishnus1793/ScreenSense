package com.screensense.data.local.dao

import androidx.room.*
import com.screensense.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<UsageSessionEntity>)
    @Query("DELETE FROM usage_session WHERE startTime >= :from AND startTime < :to") suspend fun deleteBetween(from: Long, to: Long)
    @Query("SELECT MIN(startTime) FROM usage_session") suspend fun minStart(): Long?
    @Query("SELECT MAX(startTime) FROM usage_session") suspend fun maxStart(): Long?
    @Query("SELECT * FROM usage_session WHERE startTime >= :from AND startTime < :to ORDER BY startTime")
    suspend fun between(from: Long, to: Long): List<UsageSessionEntity>
}

@Dao interface AppUsageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(items: List<AppUsageEntity>)
    @Query("DELETE FROM app_usage WHERE usageDate = :date") suspend fun deleteForDate(date: String)
    @Query("SELECT * FROM app_usage WHERE usageDate = :date ORDER BY totalDuration DESC")
    fun observeForDate(date: String): Flow<List<AppUsageEntity>>
    @Query("SELECT appName FROM app_usage WHERE packageName = :pkg ORDER BY usageDate DESC LIMIT 1")
    suspend fun lastKnownName(pkg: String): String?
    @Query("SELECT * FROM app_usage WHERE usageDate BETWEEN :from AND :to ORDER BY usageDate")
    suspend fun range(from: String, to: String): List<AppUsageEntity>
    @Query("SELECT MIN(usageDate) FROM app_usage") suspend fun minDate(): String?
    @Query("DELETE FROM app_usage") suspend fun clear()
}

@Dao interface DailySummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: DailySummaryEntity)
    @Query("SELECT * FROM daily_summary WHERE date = :date") fun observe(date: String): Flow<DailySummaryEntity?>
    @Query("SELECT * FROM daily_summary WHERE date BETWEEN :from AND :to ORDER BY date")
    suspend fun range(from: String, to: String): List<DailySummaryEntity>
}

@Dao interface AppCategoryDao {
    @Query("SELECT * FROM app_category") suspend fun getAll(): List<AppCategoryEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: AppCategoryEntity)
}

@Dao interface InsightDao {
    @Insert suspend fun insertAll(items: List<InsightEntity>)
    @Query("SELECT * FROM insight ORDER BY priority DESC, generatedAt DESC") fun observeAll(): Flow<List<InsightEntity>>
}

@Dao interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: GoalEntity)
    @Query("SELECT * FROM goal") fun observeAll(): Flow<List<GoalEntity>>
}

@Dao interface ExportRecordDao {
    @Insert suspend fun insert(item: ExportRecordEntity): Long
    @Query("SELECT * FROM export_record ORDER BY createdAt DESC") fun observeAll(): Flow<List<ExportRecordEntity>>
    @Query("DELETE FROM export_record WHERE id = :id") suspend fun delete(id: Long)
}

@Dao interface AppFilterDao {
    @Query("SELECT * FROM app_filter") suspend fun getAll(): List<AppFilterEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertIfAbsent(items: List<AppFilterEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: AppFilterEntity)
}
