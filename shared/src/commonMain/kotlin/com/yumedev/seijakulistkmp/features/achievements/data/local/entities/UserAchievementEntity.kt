package com.yumedev.seijakulistkmp.features.achievements.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "user_achievements",
    foreignKeys = [
        ForeignKey(
            entity = AchievementEntity::class,
            parentColumns = ["id"],
            childColumns = ["achievement_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["achievement_id"]),
        Index(value = ["is_unlocked"]),
        Index(value = ["user_id", "achievement_id"], unique = true)
    ]
)
data class UserAchievementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "achievement_id")
    val achievementId: String,

    @ColumnInfo(name = "current_value")
    val currentValue: Int,

    @ColumnInfo(name = "target_value")
    val targetValue: Int,

    @ColumnInfo(name = "is_unlocked")
    val isUnlocked: Boolean,

    @ColumnInfo(name = "unlocked_at")
    val unlockedAt: Long?,

    @ColumnInfo(name = "last_checked_at")
    val lastCheckedAt: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean,

    @ColumnInfo(name = "needs_sync")
    val needsSync: Boolean
)
