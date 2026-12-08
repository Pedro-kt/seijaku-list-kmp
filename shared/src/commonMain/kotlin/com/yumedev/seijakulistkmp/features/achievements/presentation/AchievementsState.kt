package com.yumedev.seijakulistkmp.features.achievements.presentation

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import kotlin.math.pow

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
        get() = if (userLevel != null && userLevel.pointsToNextLevel > 0) {
            val currentLevelPoints = userLevel.totalPoints - userLevel.pointsToNextLevel
            val levelRange = calculatePointsForLevel(userLevel.currentLevel + 1) - calculatePointsForLevel(userLevel.currentLevel)
            if (levelRange > 0) {
                (userLevel.totalPoints - calculatePointsForLevel(userLevel.currentLevel)).toFloat() / levelRange.toFloat()
            } else {
                1f
            }
        } else {
            0f
        }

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

    private fun calculatePointsForLevel(level: Int): Int {
        if (level <= 1) return 0
        var total = 0
        for (i in 2..level) {
            total += (100 * i.toDouble().pow(1.5)).toInt()
        }
        return total
    }
}
