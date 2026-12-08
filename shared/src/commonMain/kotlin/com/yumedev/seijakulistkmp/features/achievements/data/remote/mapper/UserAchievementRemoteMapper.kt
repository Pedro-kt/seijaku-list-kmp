package com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto

fun UserAchievementEntity.toDto(syncedAt: Long): UserAchievementDto {
    return UserAchievementDto(
        achievementId = achievementId,
        currentValue = currentValue,
        targetValue = targetValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt,
        lastCheckedAt = lastCheckedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncedAt = syncedAt
    )
}
