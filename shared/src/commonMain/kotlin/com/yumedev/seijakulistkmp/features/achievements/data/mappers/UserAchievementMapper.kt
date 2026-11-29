package com.yumedev.seijakulistkmp.features.achievements.data.mappers

import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import kotlinx.datetime.Instant

fun UserAchievementEntity.toDomain(achievement: Achievement): UserAchievement {
    val progress = if (targetValue > 0) {
        (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    return UserAchievement(
        id = id,
        userId = userId,
        achievement = achievement,
        currentValue = currentValue,
        targetValue = targetValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt?.let { Instant.fromEpochMilliseconds(it) },
        lastCheckedAt = Instant.fromEpochMilliseconds(lastCheckedAt),
        progress = progress
    )
}

fun UserAchievement.toEntity(): UserAchievementEntity {
    return UserAchievementEntity(
        id = id,
        userId = userId,
        achievementId = achievement.id,
        currentValue = currentValue,
        targetValue = targetValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt?.toEpochMilliseconds(),
        lastCheckedAt = lastCheckedAt.toEpochMilliseconds(),
        createdAt = lastCheckedAt.toEpochMilliseconds(),
        updatedAt = lastCheckedAt.toEpochMilliseconds(),
        isSynced = false,
        needsSync = true
    )
}
