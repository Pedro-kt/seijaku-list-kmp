package com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto

fun UserAchievementEntity.toDto(): UserAchievementDto {
    return UserAchievementDto(
        achievementId = achievementId,
        currentValue = currentValue,
        targetValue = targetValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt,
        lastCheckedAt = lastCheckedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncedAt = if (isSynced) updatedAt else null
    )
}

fun UserAchievementDto.toEntity(id: Long = 0, userId: String): UserAchievementEntity {
    return UserAchievementEntity(
        id = id,
        userId = userId,
        achievementId = achievementId,
        currentValue = currentValue,
        targetValue = targetValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt,
        lastCheckedAt = lastCheckedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = true,
        needsSync = false
    )
}
