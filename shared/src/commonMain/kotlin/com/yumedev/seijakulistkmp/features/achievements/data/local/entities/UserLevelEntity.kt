package com.yumedev.seijakulistkmp.features.achievements.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "user_level",
    indices = [Index(value = ["user_id"], unique = true)]
)
data class UserLevelEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "current_level")
    val currentLevel: Int,

    @ColumnInfo(name = "total_points")
    val totalPoints: Int,

    @ColumnInfo(name = "achievements_unlocked")
    val achievementsUnlocked: Int,

    @ColumnInfo(name = "total_achievements")
    val totalAchievements: Int,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
