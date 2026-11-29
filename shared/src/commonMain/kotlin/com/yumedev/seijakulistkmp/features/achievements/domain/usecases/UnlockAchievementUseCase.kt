package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.calculateLevelFromPoints
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.datetime.Clock

class UnlockAchievementUseCase(
    private val repository: AchievementsRepository,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao
) {
    suspend operator fun invoke(userId: String, achievement: Achievement): Achievement {
        val now = Clock.System.now().toEpochMilliseconds()

        val userAchievement = userAchievementDao.getUserAchievement(userId, achievement.id)

        if (userAchievement != null && !userAchievement.isUnlocked) {
            val updated = userAchievement.copy(
                isUnlocked = true,
                unlockedAt = now,
                currentValue = userAchievement.targetValue,
                updatedAt = now,
                needsSync = true
            )
            userAchievementDao.updateUserAchievement(updated)

            val userLevel = userLevelDao.getUserLevel(userId).firstOrNull()
            if (userLevel != null) {
                val newTotalPoints = userLevel.totalPoints + achievement.points
                val newLevel = calculateLevelFromPoints(newTotalPoints)
                val newAchievementsUnlocked = userLevel.achievementsUnlocked + 1

                val updatedLevel = userLevel.copy(
                    currentLevel = newLevel,
                    totalPoints = newTotalPoints,
                    achievementsUnlocked = newAchievementsUnlocked,
                    updatedAt = now
                )
                userLevelDao.updateUserLevel(updatedLevel)
            }
        }

        return achievement
    }
}
