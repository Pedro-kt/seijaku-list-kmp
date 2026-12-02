package com.yumedev.seijakulistkmp.features.achievements.domain.repository

import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import kotlinx.coroutines.flow.Flow

interface AchievementsRepository {

    fun getAllAchievements(): Flow<List<Achievement>>

    fun getAchievementsByCategory(categoryId: String): Flow<List<Achievement>>

    suspend fun getAchievementById(id: String): Achievement?

    fun getAllCategories(): Flow<List<AchievementCategory>>

    fun getUserAchievements(userId: String): Flow<List<UserAchievement>>

    fun getUnlockedAchievements(userId: String): Flow<List<UserAchievement>>

    suspend fun getUserAchievement(userId: String, achievementId: String): UserAchievement?

    fun getUserLevel(userId: String): Flow<UserLevel?>

    suspend fun initializeUserAchievements(userId: String)

    suspend fun checkAndUnlockAchievements(userId: String, trigger: AchievementTrigger): List<Achievement>

    suspend fun updateAchievementProgress(userId: String, achievementId: String, currentValue: Int)

    suspend fun syncAchievements(userId: String)

    suspend fun seedAchievementsIfNeeded()
}
