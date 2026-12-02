package com.yumedev.seijakulistkmp.features.achievements.domain.models

data class UserLevel(
    val userId: String,
    val currentLevel: Int,
    val totalPoints: Int,
    val pointsToNextLevel: Int,
    val achievementsUnlocked: Int,
    val totalAchievements: Int
)
