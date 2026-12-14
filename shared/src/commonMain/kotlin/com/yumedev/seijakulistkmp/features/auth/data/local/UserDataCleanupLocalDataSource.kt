package com.yumedev.seijakulistkmp.features.auth.data.local

import androidx.room3.executeSQL
import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase

class UserDataCleanupLocalDataSource(
    private val database: TrackingDatabase
) {
    suspend fun clearUserData() {
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                USER_TABLES.forEach { table ->
                    executeSQL("DELETE FROM $table")
                }
            }
        }
    }

    private companion object {
        val USER_TABLES = listOf(
            "media_list_entries",
            "user_profiles",
            "favorite_episodes",
            "favorite_media",
            "user_achievements",
            "user_level",
            "airing_schedules",
            "media_next_airing"
        )
    }
}
