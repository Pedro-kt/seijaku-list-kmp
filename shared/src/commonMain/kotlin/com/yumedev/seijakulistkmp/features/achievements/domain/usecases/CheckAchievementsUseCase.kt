package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.data.checker.AchievementChecker
import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.achievements.domain.notifier.AchievementNotifier
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class CheckAchievementsUseCase(
    private val achievementChecker: AchievementChecker,
    private val unlockAchievementUseCase: UnlockAchievementUseCase,
    private val achievementNotifier: AchievementNotifier,
    private val achievementDao: AchievementDao,
    private val userAchievementDao: UserAchievementDao,
    private val metricsCalculator: MetricsCalculator,
    private val requirementEngine: RequirementEngine,
    private val firestoreDataSource: FirestoreAchievementsDataSource,
    private val getCurrentUser: GetCurrentUserUseCase
) {
    suspend operator fun invoke(userId: String, trigger: AchievementTrigger): List<Achievement> {
        // Asegurar que todos los logros están inicializados
        ensureUserAchievementsInitialized(userId)

        val achievementsToUnlock = achievementChecker.check(userId, trigger)

        val unlockedAchievements = mutableListOf<Achievement>()
        for (achievement in achievementsToUnlock) {
            val unlocked = unlockAchievementUseCase(userId, achievement)
            unlockedAchievements.add(unlocked)
            achievementNotifier.notifyUnlocked(unlocked)
        }

        val metrics = metricsCalculator.calculateMetrics(userId)
        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: emptyList()
        val userAchievements = userAchievementDao.getUserAchievements(userId).firstOrNull() ?: emptyList()
        val unlockedIds = achievementsToUnlock.map { it.id }.toSet()

        val achievementsMap = allAchievements.associateBy { it.id }

        for (userAchievement in userAchievements) {
            if (userAchievement.isUnlocked || userAchievement.achievementId in unlockedIds) continue

            val achievementEntity = achievementsMap[userAchievement.achievementId] ?: continue
            val achievement = achievementEntity.toDomain()

            val currentValue = requirementEngine.getCurrentValue(achievement.requirement, metrics)

            if (userAchievement.currentValue != currentValue) {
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
                        println("Failed to sync achievement progress to Firestore: ${e.message}")
                    }
                }
            }
        }

        return unlockedAchievements
    }

    private suspend fun ensureUserAchievementsInitialized(userId: String) {
        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: return
        val existingUserAchievements = userAchievementDao.getAllByUser(userId)
        val existingAchievementIds = existingUserAchievements.map { it.achievementId }.toSet()
        val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()

        allAchievements.forEach { achievementEntity ->
            if (achievementEntity.id !in existingAchievementIds) {
                val achievement = achievementEntity.toDomain()
                val targetValue = when (val req = achievement.requirement) {
                    is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Counter -> req.target
                    is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Diversity -> req.target
                    is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.SpecialMedia -> req.mediaIds.size
                    is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.MultiCondition -> 1
                }

                val userAchievement = com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity(
                    id = 0,
                    userId = userId,
                    achievementId = achievement.id,
                    currentValue = 0,
                    targetValue = targetValue,
                    isUnlocked = false,
                    unlockedAt = null,
                    lastCheckedAt = now,
                    createdAt = now,
                    updatedAt = now,
                    isSynced = false,
                    needsSync = false
                )
                userAchievementDao.insertUserAchievement(userAchievement)
            }
        }
    }
}
