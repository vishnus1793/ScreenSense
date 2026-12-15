package com.screensense.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** v1 -> v2: adds the export history table. Existing usage data is untouched. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `export_record` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fileName` TEXT NOT NULL, `format` TEXT NOT NULL, " +
            "`createdAt` INTEGER NOT NULL, `periodStart` TEXT NOT NULL, `periodEnd` TEXT NOT NULL, `sizeBytes` INTEGER NOT NULL, `status` TEXT NOT NULL, " +
            "`filePath` TEXT NOT NULL, `configJson` TEXT NOT NULL)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_export_record_createdAt` ON `export_record` (`createdAt`)")
    }
}
