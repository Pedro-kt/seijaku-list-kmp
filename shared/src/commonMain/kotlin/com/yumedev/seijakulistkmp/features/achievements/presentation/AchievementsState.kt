package com.yumedev.seijakulistkmp.features.achievements.presentation

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel

data class AchievementsState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val userLevel: UserLevel? = null,
    val categories: List<AchievementCategory> = emptyList(),
    val selectedCategoryId: String? = null,
    val achievements: List<UserAchievement> = emptyList(),
    val filteredAchievements: List<UserAchievement> = emptyList()
) {
    val levelProgress: Float
        get() = userLevel?.progressToNextLevel ?: 0f

    val unlockedCount: Int
        get() = achievements.count { it.isUnlocked }

    val totalCount: Int
        get() = achievements.size

    val completionPercentage: Int
        get() = if (totalCount > 0) {
            ((unlockedCount.toFloat() / totalCount.toFloat()) * 100).toInt()
        } else {
            0
        }
}
