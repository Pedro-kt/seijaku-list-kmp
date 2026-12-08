package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest

data class AchievementsSummary(
    val level: UserLevel,
    val unlockedCount: Int,
    val totalCount: Int
)

class ObserveAchievementsSummaryUseCase(
    private val repository: AchievementsRepository,
    private val userIdProvider: AchievementsUserIdProvider
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<AchievementsSummary> =
        userIdProvider.userId.flatMapLatest { userId ->
            combine(
                repository.getUserLevel(userId),
                repository.getUnlockedAchievements(userId),
                repository.getAllAchievements()
            ) { level, unlocked, catalog ->
                AchievementsSummary(
                    level = level ?: emptyLevel(userId, catalog.size),
                    unlockedCount = unlocked.size,
                    totalCount = catalog.size
                )
            }
        }.distinctUntilChanged()

    companion object {
        fun emptyLevel(userId: String, totalAchievements: Int) = UserLevel(
            userId = userId,
            currentLevel = 1,
            totalPoints = 0,
            pointsToNextLevel = UserLevelCalculator.calculatePointsToNextLevel(0),
            progressToNextLevel = 0f,
            isMaxLevel = false,
            achievementsUnlocked = 0,
            totalAchievements = totalAchievements
        )
    }
}
