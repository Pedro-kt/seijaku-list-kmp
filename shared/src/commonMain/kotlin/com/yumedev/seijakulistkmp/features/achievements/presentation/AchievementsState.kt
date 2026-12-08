package com.yumedev.seijakulistkmp.features.achievements.presentation

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel

sealed interface AchievementsContent {
    data object Loading : AchievementsContent
    data object Error : AchievementsContent
    data object Empty : AchievementsContent
    data class Ready(
        val userLevel: UserLevel,
        val categories: List<AchievementCategory>,
        val achievements: List<UserAchievement>
    ) : AchievementsContent
}

data class AchievementsState(
    val content: AchievementsContent = AchievementsContent.Loading,
    val selectedCategoryId: String? = null,
    val isEnabled: Boolean = true
) {
    private val ready: AchievementsContent.Ready?
        get() = content as? AchievementsContent.Ready

    val userLevel: UserLevel?
        get() = ready?.userLevel

    val categories: List<AchievementCategory>
        get() = ready?.categories.orEmpty()

    val achievements: List<UserAchievement>
        get() = ready?.achievements.orEmpty()

    val filteredAchievements: List<UserAchievement>
        get() = selectedCategoryId?.let { id -> achievements.filter { it.achievement.categoryId == id } }
            ?: achievements

    val unlockedCount: Int
        get() = achievements.count { it.isUnlocked }

    val totalCount: Int
        get() = achievements.size

    val levelProgress: Float
        get() = userLevel?.progressToNextLevel ?: 0f
}
