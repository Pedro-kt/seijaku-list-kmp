package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.calculateLevelFromPoints
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

class UnlockAchievementUseCase(
    private val repository: AchievementsRepository,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao,
    private val firestoreDataSource: FirestoreAchievementsDataSource,
    private val getCurrentUser: GetCurrentUserUseCase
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
                needsSync = false,
                isSynced = true
            )
            userAchievementDao.updateUserAchievement(updated)

            var updatedLevel: UserLevelEntity? = null
            val userLevel = userLevelDao.getUserLevel(userId).firstOrNull()
            if (userLevel != null) {
                val newTotalPoints = userLevel.totalPoints + achievement.points
                val newLevel = calculateLevelFromPoints(newTotalPoints)
                val newAchievementsUnlocked = userLevel.achievementsUnlocked + 1

                updatedLevel = userLevel.copy(
                    currentLevel = newLevel,
                    totalPoints = newTotalPoints,
                    achievementsUnlocked = newAchievementsUnlocked,
                    updatedAt = now
                )
                userLevelDao.updateUserLevel(updatedLevel)
            }

            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
                try {
                    val currentUser = getCurrentUser().first()
                    if (currentUser != null) {
                        val dto = updated.toDto()
                        firestoreDataSource.saveAchievement(currentUser.uid, dto)

                        if (updatedLevel != null) {
                            val levelDto = updatedLevel.toDto()
                            firestoreDataSource.saveUserLevel(currentUser.uid, levelDto)
                        }
                    }
                } catch (e: Exception) {
                    val needsSyncUpdate = updated.copy(
                        needsSync = true,
                        isSynced = false
                    )
                    userAchievementDao.updateUserAchievement(needsSyncUpdate)
                }
            }
        }

        return achievement
    }
}
