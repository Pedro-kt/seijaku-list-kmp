package com.yumedev.seijakulistkmp.features.achievements.domain.models

import kotlinx.datetime.Instant

data class Achievement(
    val id: String,
    val categoryId: String,
    val nameKey: String,
    val descriptionKey: String,
    val iconName: String,
    val shapeName: String,
    val tier: AchievementTier,
    val points: Int,
    val isSecret: Boolean,
    val isTemporal: Boolean,
    val temporalStartDate: Instant?,
    val temporalEndDate: Instant?,
    val requirement: AchievementRequirement,
    val order: Int
)
