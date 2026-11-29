package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.Flow

class GetUserAchievementsWithProgressUseCase(
    private val repository: AchievementsRepository
) {
    operator fun invoke(userId: String, unlockedOnly: Boolean = false): Flow<List<UserAchievement>> {
        return if (unlockedOnly) {
            repository.getUnlockedAchievements(userId)
        } else {
            repository.getUserAchievements(userId)
        }
    }
}
