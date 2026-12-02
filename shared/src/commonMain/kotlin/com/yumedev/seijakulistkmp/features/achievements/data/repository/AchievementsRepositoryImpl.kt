package com.yumedev.seijakulistkmp.features.achievements.data.repository

import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsSeed
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementCategoryDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.calculateLevelFromPoints
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomain
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

class AchievementsRepositoryImpl(
    private val achievementDao: AchievementDao,
    private val achievementCategoryDao: AchievementCategoryDao,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao
) : AchievementsRepository {

    override fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAchievementsByCategory(categoryId: String): Flow<List<Achievement>> {
        return achievementDao.getAchievementsByCategory(categoryId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getAchievementById(id: String): Achievement? {
        return achievementDao.getAchievementById(id)?.toDomain()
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
        ) { userAchievements, achievements ->
            val achievementsMap = achievements.associateBy { it.id }
            userAchievements.mapNotNull { userAchievementEntity ->
                val achievement = achievementsMap[userAchievementEntity.achievementId]?.toDomain()
                achievement?.let { userAchievementEntity.toDomain(it) }
            }
        }
    }

    override fun getUnlockedAchievements(userId: String): Flow<List<UserAchievement>> {
        return combine(
            userAchievementDao.getUnlockedAchievements(userId),
            achievementDao.getAllAchievements()
        ) { userAchievements, achievements ->
            val achievementsMap = achievements.associateBy { it.id }
            userAchievements.mapNotNull { userAchievementEntity ->
                val achievement = achievementsMap[userAchievementEntity.achievementId]?.toDomain()
                achievement?.let { userAchievementEntity.toDomain(it) }
            }
        }
    }

    override suspend fun getUserAchievement(userId: String, achievementId: String): UserAchievement? {
        val userAchievementEntity = userAchievementDao.getUserAchievement(userId, achievementId) ?: return null
        val achievement = achievementDao.getAchievementById(achievementId)?.toDomain() ?: return null
        return userAchievementEntity.toDomain(achievement)
    }

    override fun getUserLevel(userId: String): Flow<UserLevel?> {
        return userLevelDao.getUserLevel(userId).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun initializeUserAchievements(userId: String) {
        val allAchievements = achievementDao.getAllAchievements().firstOrNull() ?: emptyList()
        val existingUserAchievements = userAchievementDao.getAllByUser(userId)
        val now = Clock.System.now().toEpochMilliseconds()

        val existingAchievementIds = existingUserAchievements.map { it.achievementId }.toSet()

        allAchievements.forEach { achievementEntity ->
            if (achievementEntity.id !in existingAchievementIds) {
                val achievement = achievementEntity.toDomain()
                val userAchievement = UserAchievementEntity(
                    id = 0,
                    userId = userId,
                    achievementId = achievement.id,
                    currentValue = 0,
                    targetValue = getTargetValue(achievement),
                    isUnlocked = false,
                    unlockedAt = null,
                    lastCheckedAt = now,
                    createdAt = now,
                    updatedAt = now,
                    isSynced = false,
                    needsSync = false
                )
                userAchievementDao.insertUserAchievement(userAchievement)
            }
        }

        val existingLevel = userLevelDao.getUserLevel(userId).firstOrNull()
        if (existingLevel == null) {
            val totalAchievements = allAchievements.size
            val userLevel = UserLevelEntity(
                userId = userId,
                currentLevel = 1,
                totalPoints = 0,
                achievementsUnlocked = 0,
                totalAchievements = totalAchievements,
                updatedAt = now
            )
            userLevelDao.insertUserLevel(userLevel)
        }
    }

    override suspend fun checkAndUnlockAchievements(
        userId: String,
        trigger: AchievementTrigger
    ): List<Achievement> {
        return emptyList()
    }

    override suspend fun updateAchievementProgress(
        userId: String,
        achievementId: String,
        currentValue: Int
    ) {
        val userAchievement = userAchievementDao.getUserAchievement(userId, achievementId) ?: return
        val updated = userAchievement.copy(
            currentValue = currentValue,
            updatedAt = Clock.System.now().toEpochMilliseconds(),
            needsSync = true
        )
        userAchievementDao.updateUserAchievement(updated)
    }

    override suspend fun syncAchievements(userId: String) {
        val achievementsToSync = userAchievementDao.getAchievementsNeedingSync(userId)
        if (achievementsToSync.isEmpty()) return

        val ids = achievementsToSync.map { it.id }
        userAchievementDao.markAsSynced(ids)
    }

    override suspend fun seedAchievementsIfNeeded() {
        try {
            achievementCategoryDao.insertCategories(AchievementsSeed.categories)
            achievementDao.insertAchievements(AchievementsSeed.achievements)
        } catch (e: Exception) {
            // Silently fail - achievements may already be seeded
        }
    }

    private fun getTargetValue(achievement: Achievement): Int {
        return when (val req = achievement.requirement) {
            is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Counter -> req.target
            is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Diversity -> req.target
            is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.SpecialMedia -> 1
            is com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.MultiCondition -> 1
        }
    }
}
