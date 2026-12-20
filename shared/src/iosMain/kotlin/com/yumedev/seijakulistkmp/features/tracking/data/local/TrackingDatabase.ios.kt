package com.yumedev.seijakulistkmp.features.tracking.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import platform.Foundation.NSHomeDirectory

actual object TrackingDatabaseBuilder {
    actual fun create(): RoomDatabase.Builder<TrackingDatabase> {
        val dbFilePath = NSHomeDirectory() + "/Documents/${TrackingDatabase.DATABASE_NAME}"
        return Room.databaseBuilder<TrackingDatabase>(
            name = dbFilePath,
            factory = { TrackingDatabase::class.instantiateImpl() }
        ).addMigrations(MIGRATION_1_2, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18)
    }
}
