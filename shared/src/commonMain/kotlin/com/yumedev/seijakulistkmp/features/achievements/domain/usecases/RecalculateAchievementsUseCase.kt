package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.data.checker.AchievementChecker
import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import kotlinx.coroutines.flow.firstOrNull

class RecalculateAchievementsUseCase(
    private val achievementDao: AchievementDao,
    private val userAchievementDao: UserAchievementDao,
    private val metricsCalculator: MetricsCalculator,
    private val requirementEngine: RequirementEngine,
    private val unlockAchievementUseCase: UnlockAchievementUseCase
) {
    suspend operator fun invoke(userId: String): Int {
        val metrics = metricsCalculator.calculateMetrics(userId)

        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: emptyList()
        val userAchievements = userAchievementDao.getUserAchievements(userId).firstOrNull() ?: emptyList()

        val unlockedIds = userAchievements.filter { it.isUnlocked }.map { it.achievementId }.toSet()

        var unlockedCount = 0

        for (achievementEntity in allAchievements) {
            if (achievementEntity.id in unlockedIds) continue

            val achievement = achievementEntity.toDomain()
            val isUnlocked = requirementEngine.evaluate(achievement.requirement, metrics)

            if (isUnlocked) {
                unlockAchievementUseCase(userId, achievement)
                unlockedCount++
            } else {
                val currentValue = requirementEngine.getCurrentValue(achievement.requirement, metrics)
                val userAchievement = userAchievements.find { it.achievementId == achievement.id }
                if (userAchievement != null && userAchievement.currentValue != currentValue) {
                    val updated = userAchievement.copy(
                        currentValue = currentValue,
                        updatedAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                    )
                    userAchievementDao.updateUserAchievement(updated)
                }
            }
        }

        return unlockedCount
    }
}
