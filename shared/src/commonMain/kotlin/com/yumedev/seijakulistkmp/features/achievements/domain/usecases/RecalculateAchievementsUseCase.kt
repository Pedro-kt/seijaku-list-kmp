package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.data.checker.AchievementChecker
import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.achievements.domain.notifier.AchievementNotifier
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class RecalculateAchievementsUseCase(
    private val achievementDao: AchievementDao,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao,
    private val metricsCalculator: MetricsCalculator,
    private val requirementEngine: RequirementEngine,
    private val unlockAchievementUseCase: UnlockAchievementUseCase,
    private val achievementNotifier: AchievementNotifier,
    private val firestoreDataSource: FirestoreAchievementsDataSource,
    private val getCurrentUser: GetCurrentUserUseCase
) {
    suspend operator fun invoke(userId: String, notifyUser: Boolean = false): Int {
        val metrics = metricsCalculator.calculateMetrics(userId)

        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: emptyList()
        val userAchievements = userAchievementDao.getUserAchievements(userId).firstOrNull() ?: emptyList()

        val unlockedIds = userAchievements.filter { it.isUnlocked }.map { it.achievementId }.toSet()

        var unlockedCount = 0

        for (achievementEntity in allAchievements) {
            if (achievementEntity.id in unlockedIds) continue

            val achievement = achievementEntity.toDomain()
            val currentValue = requirementEngine.getCurrentValue(achievement.requirement, metrics)
            val isUnlocked = requirementEngine.evaluate(achievement.requirement, metrics)

            if (isUnlocked) {
                val unlockedAchievement = unlockAchievementUseCase(userId, achievement)
                if (notifyUser) {
                    achievementNotifier.notifyUnlocked(unlockedAchievement)
                }
                unlockedCount++
            } else {
                val userAchievement = userAchievements.find { it.achievementId == achievement.id }
                if (userAchievement != null && userAchievement.currentValue != currentValue) {
                    val updated = userAchievement.copy(
                        currentValue = currentValue,
                        updatedAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                    )
                    userAchievementDao.updateUserAchievement(updated)

                    CoroutineScope(Dispatchers.Default).launch {
                        try {
                            val currentUser = getCurrentUser().first()
                            if (currentUser != null) {
                                val dto = updated.toDto()
                                firestoreDataSource.saveAchievement(currentUser.uid, dto)
                            }
                        } catch (e: Exception) {
                        }
                    }
                }
            }
        }

        val currentLevel = userLevelDao.getUserLevel(userId).firstOrNull()
        if (currentLevel != null) {
            val unlockedList = userAchievements.filter { it.isUnlocked }.map { it.achievementId }
            val actualUnlockedCount = unlockedList.size

            if (currentLevel.achievementsUnlocked != actualUnlockedCount) {
                val totalPoints = allAchievements
                    .filter { it.id in unlockedList }
                    .sumOf { it.points }

                val newLevel = com.yumedev.seijakulistkmp.features.achievements.data.mappers.calculateLevelFromPoints(totalPoints)

                val correctedLevel = currentLevel.copy(
                    currentLevel = newLevel,
                    totalPoints = totalPoints,
                    achievementsUnlocked = actualUnlockedCount,
                    totalAchievements = allAchievements.size,
                    updatedAt = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
                )

                userLevelDao.updateUserLevel(correctedLevel)
            }
        }

        return unlockedCount
    }
}
