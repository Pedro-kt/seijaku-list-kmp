package com.yumedev.seijakulistkmp.features.achievements.data.checker

import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import kotlinx.coroutines.flow.firstOrNull

class AchievementChecker(
    private val achievementDao: AchievementDao,
    private val userAchievementDao: UserAchievementDao,
    private val metricsCalculator: MetricsCalculator,
    private val requirementEngine: RequirementEngine
) {

    suspend fun check(userId: String, trigger: AchievementTrigger): List<Achievement> {
        val metrics = metricsCalculator.calculateMetrics(userId)

        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: emptyList()
        val userAchievements = userAchievementDao.getUserAchievements(userId).firstOrNull() ?: emptyList()

        val unlockedIds = userAchievements.filter { it.isUnlocked }.map { it.achievementId }.toSet()

        val achievementsToCheck = allAchievements
            .filter { it.id !in unlockedIds }
            .filter { isRelevantForTrigger(it.toDomain(), trigger) }

        val newlyUnlocked = mutableListOf<Achievement>()

        for (achievementEntity in achievementsToCheck) {
            val achievement = achievementEntity.toDomain()
            val isUnlocked = requirementEngine.evaluate(achievement.requirement, metrics)

            if (isUnlocked) {
                newlyUnlocked.add(achievement)
            }
        }

        return newlyUnlocked
    }

    private fun isRelevantForTrigger(achievement: Achievement, trigger: AchievementTrigger): Boolean {
        return true
    }
}
