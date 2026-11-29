package com.yumedev.seijakulistkmp.features.achievements.data.mappers

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import kotlin.math.pow

fun UserLevelEntity.toDomain(): UserLevel {
    val pointsToNextLevel = calculatePointsToNextLevel(currentLevel, totalPoints)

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

fun calculatePointsToNextLevel(currentLevel: Int, totalPoints: Int): Int {
    val pointsForNextLevel = calculatePointsForLevel(currentLevel + 1)
    return (pointsForNextLevel - totalPoints).coerceAtLeast(0)
}

fun calculatePointsForLevel(level: Int): Int {
    if (level <= 1) return 0
    return (100 * (level - 1).toDouble().pow(1.5)).toInt()
}

fun calculateLevelFromPoints(totalPoints: Int): Int {
    var level = 1
    while (calculatePointsForLevel(level + 1) <= totalPoints) {
        level++
    }
    return level
}
