package com.yumedev.seijakulistkmp.features.achievements.data.mappers

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel

fun UserLevelEntity.toDomain(): UserLevel {
    val level = UserLevelCalculator.calculateLevel(totalPoints)

    return UserLevel(
        userId = userId,
        currentLevel = level,
        totalPoints = totalPoints,
        pointsToNextLevel = UserLevelCalculator.calculatePointsToNextLevel(totalPoints),
        progressToNextLevel = UserLevelCalculator.calculateProgressToNextLevel(totalPoints),
        isMaxLevel = UserLevelCalculator.isMaxLevel(level),
        achievementsUnlocked = achievementsUnlocked,
        totalAchievements = totalAchievements
    )
}

fun UserLevel.toEntity(updatedAt: Long): UserLevelEntity {
    return UserLevelEntity(
        userId = userId,
        currentLevel = currentLevel,
        totalPoints = totalPoints,
        achievementsUnlocked = achievementsUnlocked,
        totalAchievements = totalAchievements,
        updatedAt = updatedAt
    )
}

fun calculateLevelFromPoints(totalPoints: Int): Int {
    return UserLevelCalculator.calculateLevel(totalPoints)
}
