package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.Flow

class GetAchievementsUseCase(
    private val repository: AchievementsRepository
) {
    operator fun invoke(categoryId: String? = null): Flow<List<Achievement>> {
        return if (categoryId != null) {
            repository.getAchievementsByCategory(categoryId)
        } else {
            repository.getAllAchievements()
        }
    }
}
