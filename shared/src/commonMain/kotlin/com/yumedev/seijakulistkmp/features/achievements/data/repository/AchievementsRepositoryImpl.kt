package com.yumedev.seijakulistkmp.features.achievements.data.repository

import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementCategoryDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainList
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainOrNull
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class AchievementsRepositoryImpl(
    private val achievementDao: AchievementDao,
    private val achievementCategoryDao: AchievementCategoryDao,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao
) : AchievementsRepository {

    override fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { it.toDomainList() }
    }

    override fun getAchievementsByCategory(categoryId: String): Flow<List<Achievement>> {
        return achievementDao.getAchievementsByCategory(categoryId).map { it.toDomainList() }
    }

    override fun getAllCategories(): Flow<List<AchievementCategory>> {
        return achievementCategoryDao.getAllCategories().map { entities ->
            entities.map { entity ->
                AchievementCategory(
                    id = entity.id,
                    name = entity.nameKey,
                    iconName = entity.iconName,
                    color = entity.color,
                    order = entity.order
                )
            }
        }
    }

    override fun getUserAchievements(userId: String): Flow<List<UserAchievement>> {
        return combine(
            userAchievementDao.getUserAchievements(userId),
            achievementDao.getAllAchievements()
        ) { userAchievements, achievements -> join(userAchievements, achievements) }
    }

    override fun getUnlockedAchievements(userId: String): Flow<List<UserAchievement>> {
        return combine(
            userAchievementDao.getUnlockedAchievements(userId),
            achievementDao.getAllAchievements()
        ) { userAchievements, achievements -> join(userAchievements, achievements) }
    }

    override fun getUserLevel(userId: String): Flow<UserLevel?> {
        return userLevelDao.getUserLevel(userId).map { entity -> entity?.toDomain() }
    }

    private fun join(
        userAchievements: List<UserAchievementEntity>,
        achievements: List<AchievementEntity>
    ): List<UserAchievement> {
        val achievementsById = achievements.associateBy { it.id }
        return userAchievements.mapNotNull { userAchievement ->
            achievementsById[userAchievement.achievementId]
                ?.toDomainOrNull()
                ?.let { userAchievement.toDomain(it) }
        }
    }
}
