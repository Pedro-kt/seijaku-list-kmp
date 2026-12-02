package com.yumedev.seijakulistkmp.features.achievements.domain.models

import kotlinx.datetime.Instant

data class UserAchievement(
    val id: Long,
    val userId: String,
    val achievement: Achievement,
    val currentValue: Int,
    val targetValue: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Instant?,
    val lastCheckedAt: Instant,
    val progress: Float
)
