package com.yumedev.seijakulistkmp.features.tracking.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

actual object TrackingDatabaseBuilder {
    private lateinit var appContext: Context

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    actual fun create(): RoomDatabase.Builder<TrackingDatabase> {
        val dbFile = appContext.getDatabasePath(TrackingDatabase.DATABASE_NAME)
        return Room.databaseBuilder<TrackingDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        ).addMigrations(MIGRATION_1_2, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18)
    }
}
