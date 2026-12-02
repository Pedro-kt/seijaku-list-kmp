package com.yumedev.seijakulistkmp.features.achievements.data.mappers

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel

fun UserLevelEntity.toDomain(): UserLevel {
    val pointsToNextLevel = UserLevelCalculator.calculatePointsToNextLevel(currentLevel, totalPoints)

    return UserLevel(
        userId = userId,
        currentLevel = currentLevel,
        totalPoints = totalPoints,
        pointsToNextLevel = pointsToNextLevel,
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
