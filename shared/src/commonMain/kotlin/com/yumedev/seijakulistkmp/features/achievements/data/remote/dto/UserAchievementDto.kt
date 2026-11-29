package com.yumedev.seijakulistkmp.features.achievements.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserAchievementDto(
    val achievementId: String = "",
    val currentValue: Int = 0,
    val targetValue: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null,
    val lastCheckedAt: Long = 0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val syncedAt: Long? = null
)
