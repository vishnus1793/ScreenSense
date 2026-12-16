package com.screensense.di

import android.content.Context
import androidx.room.Room
import com.screensense.data.local.MIGRATION_1_2
import com.screensense.data.local.MIGRATION_2_3
import com.screensense.data.local.ScreenSenseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun db(@ApplicationContext c: Context): ScreenSenseDatabase =
        Room.databaseBuilder(c, ScreenSenseDatabase::class.java, "screensense.db").addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    @Provides fun sessions(d: ScreenSenseDatabase) = d.sessionDao()
    @Provides fun appUsage(d: ScreenSenseDatabase) = d.appUsageDao()
    @Provides fun summaries(d: ScreenSenseDatabase) = d.dailySummaryDao()
    @Provides fun categories(d: ScreenSenseDatabase) = d.appCategoryDao()
    @Provides fun exportRecords(d: ScreenSenseDatabase) = d.exportRecordDao()
    @Provides fun appFilters(d: ScreenSenseDatabase) = d.appFilterDao()
}
