package com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserLevelDto

fun UserLevelEntity.toDto(): UserLevelDto {
    return UserLevelDto(
        userId = userId,
        currentLevel = currentLevel,
        totalPoints = totalPoints,
        achievementsUnlocked = achievementsUnlocked,
        totalAchievements = totalAchievements,
        updatedAt = updatedAt
    )
}

fun UserLevelDto.toEntity(): UserLevelEntity {
    return UserLevelEntity(
        userId = userId,
        currentLevel = currentLevel,
        totalPoints = totalPoints,
        achievementsUnlocked = achievementsUnlocked,
        totalAchievements = totalAchievements,
        updatedAt = updatedAt
    )
}
