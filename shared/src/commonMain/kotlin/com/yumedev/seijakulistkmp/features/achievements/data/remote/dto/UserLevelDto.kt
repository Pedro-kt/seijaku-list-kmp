package com.yumedev.seijakulistkmp.features.achievements.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserLevelDto(
    val userId: String = "",
    val currentLevel: Int = 1,
    val totalPoints: Int = 0,
    val achievementsUnlocked: Int = 0,
    val totalAchievements: Int = 0,
    val updatedAt: Long = 0
)
