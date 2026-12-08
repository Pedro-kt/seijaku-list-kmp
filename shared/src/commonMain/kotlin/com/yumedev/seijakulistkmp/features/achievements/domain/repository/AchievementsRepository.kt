package com.yumedev.seijakulistkmp.features.achievements.domain.repository

import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import kotlinx.coroutines.flow.Flow

interface AchievementsRepository {

    fun getAllAchievements(): Flow<List<Achievement>>

    fun getAchievementsByCategory(categoryId: String): Flow<List<Achievement>>

    fun getAllCategories(): Flow<List<AchievementCategory>>

    fun getUserAchievements(userId: String): Flow<List<UserAchievement>>

    fun getUnlockedAchievements(userId: String): Flow<List<UserAchievement>>

    fun getUserLevel(userId: String): Flow<UserLevel?>
}
