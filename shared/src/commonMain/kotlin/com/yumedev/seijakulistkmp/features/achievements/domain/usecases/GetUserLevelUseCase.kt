package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.Flow

class GetUserLevelUseCase(
    private val repository: AchievementsRepository
) {
    operator fun invoke(userId: String): Flow<UserLevel?> {
        return repository.getUserLevel(userId)
    }
}
