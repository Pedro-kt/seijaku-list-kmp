package com.yumedev.seijakulistkmp.features.achievements

import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementCategoryDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementCategoryEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeAchievementsDatabase {
    val achievements = MutableStateFlow<Map<String, AchievementEntity>>(emptyMap())
    val categories = MutableStateFlow<Map<String, AchievementCategoryEntity>>(emptyMap())
    val userAchievements = MutableStateFlow<List<UserAchievementEntity>>(emptyList())
    val levels = MutableStateFlow<Map<String, UserLevelEntity>>(emptyMap())
    private var nextId = 1L

    fun rows(userId: String) = userAchievements.value.filter { it.userId == userId }

    fun row(userId: String, achievementId: String) =
        userAchievements.value.first { it.userId == userId && it.achievementId == achievementId }

    private fun updateRows(predicate: (UserAchievementEntity) -> Boolean, transform: (UserAchievementEntity) -> UserAchievementEntity): Int {
        var count = 0
        userAchievements.value = userAchievements.value.map {
            if (predicate(it)) {
                count++
                transform(it)
            } else {
                it
            }
        }
        return count
    }

    val achievementDao = object : AchievementDao {
        override fun getAllAchievements(): Flow<List<AchievementEntity>> =
            achievements.map { map -> map.values.sortedBy { it.order } }

        override fun getAchievementsByCategory(categoryId: String): Flow<List<AchievementEntity>> =
            achievements.map { map -> map.values.filter { it.categoryId == categoryId }.sortedBy { it.order } }

        override suspend fun getAchievementById(id: String): AchievementEntity? = achievements.value[id]

        override suspend fun insertAchievements(achievements: List<AchievementEntity>) {
            this@FakeAchievementsDatabase.achievements.value =
                this@FakeAchievementsDatabase.achievements.value + achievements.associateBy { it.id }
        }

        override suspend fun getAchievementsCount(): Int = achievements.value.size

        override suspend fun getAllSync(): List<AchievementEntity> = achievements.value.values.sortedBy { it.order }

        override suspend fun deleteNotIn(ids: List<String>) {
            achievements.value = achievements.value.filterKeys { it in ids }
            userAchievements.value = userAchievements.value.filter { it.achievementId in ids }
        }
    }

    val categoryDao = object : AchievementCategoryDao {
        override fun getAllCategories(): Flow<List<AchievementCategoryEntity>> =
            categories.map { map -> map.values.sortedBy { it.order } }

        override suspend fun insertCategories(categories: List<AchievementCategoryEntity>) {
            this@FakeAchievementsDatabase.categories.value =
                this@FakeAchievementsDatabase.categories.value + categories.associateBy { it.id }
        }

        override suspend fun deleteNotIn(ids: List<String>) {
            categories.value = categories.value.filterKeys { it in ids }
        }
    }

    val userAchievementDao = object : UserAchievementDao {
        override fun getUserAchievements(userId: String) = userAchievements.map { list -> list.filter { it.userId == userId } }

        override fun getUnlockedAchievements(userId: String) =
            userAchievements.map { list -> list.filter { it.userId == userId && it.isUnlocked } }

        override suspend fun getUserAchievement(userId: String, achievementId: String) =
            userAchievements.value.firstOrNull { it.userId == userId && it.achievementId == achievementId }

        override suspend fun getAllByUser(userId: String) = rows(userId)

        override suspend fun getPendingUpload(userId: String) =
            rows(userId).filter { it.isUnlocked && it.needsSync }

        override suspend fun countPendingUpload(userId: String) = getPendingUpload(userId).size

        override suspend fun insertAllIgnore(achievements: List<UserAchievementEntity>) {
            val toInsert = achievements.filter { candidate ->
                userAchievements.value.none { it.userId == candidate.userId && it.achievementId == candidate.achievementId }
            }.map { it.copy(id = nextId++) }
            userAchievements.value = userAchievements.value + toInsert
        }

        override suspend fun updateUserAchievement(achievement: UserAchievementEntity) {
            updateRows({ it.id == achievement.id }) { achievement }
        }

        override suspend fun updateAll(achievements: List<UserAchievementEntity>) {
            val byId = achievements.associateBy { it.id }
            updateRows({ it.id in byId }) { byId.getValue(it.id) }
        }

        override suspend fun markUnlocked(userId: String, achievementId: String, targetValue: Int, unlockedAt: Long, now: Long) =
            updateRows({ it.userId == userId && it.achievementId == achievementId && !it.isUnlocked }) {
                it.copy(
                    isUnlocked = true,
                    unlockedAt = unlockedAt,
                    currentValue = targetValue,
                    targetValue = targetValue,
                    lastCheckedAt = now,
                    updatedAt = now,
                    needsSync = true,
                    isSynced = false
                )
            }

        override suspend fun applyRemoteUnlock(userId: String, achievementId: String, unlockedAt: Long, now: Long) =
            updateRows({ it.userId == userId && it.achievementId == achievementId && !it.isUnlocked }) {
                it.copy(
                    isUnlocked = true,
                    unlockedAt = unlockedAt,
                    currentValue = it.targetValue,
                    lastCheckedAt = now,
                    updatedAt = now,
                    needsSync = false,
                    isSynced = true
                )
            }

        override suspend fun keepEarliestUnlock(userId: String, achievementId: String, unlockedAt: Long) =
            updateRows({
                it.userId == userId && it.achievementId == achievementId && it.isUnlocked &&
                    (it.unlockedAt == null || it.unlockedAt > unlockedAt)
            }) { it.copy(unlockedAt = unlockedAt) }

        override suspend fun markUploaded(ids: List<Long>) {
            updateRows({ it.id in ids }) { it.copy(isSynced = true, needsSync = false) }
        }

        override suspend fun markNeedsUpload(userId: String, achievementId: String) {
            updateRows({ it.userId == userId && it.achievementId == achievementId }) { it.copy(needsSync = true, isSynced = false) }
        }

        override suspend fun deleteAllForUser(userId: String) {
            userAchievements.value = userAchievements.value.filter { it.userId != userId }
        }

        override fun getUnlockedCount(userId: String) =
            userAchievements.map { list -> list.count { it.userId == userId && it.isUnlocked } }

        override suspend fun countUnlocked(userId: String) = rows(userId).count { it.isUnlocked }

        override suspend fun sumUnlockedPoints(userId: String) =
            rows(userId).filter { it.isUnlocked }.sumOf { achievements.value[it.achievementId]?.points ?: 0 }
    }

    val userLevelDao = object : UserLevelDao {
        override fun getUserLevel(userId: String) = levels.map { it[userId] }

        override suspend fun getUserLevelSync(userId: String) = levels.value[userId]

        override suspend fun upsert(level: UserLevelEntity) {
            levels.value = levels.value + (level.userId to level)
        }

        override suspend fun deleteForUser(userId: String) {
            levels.value = levels.value - userId
        }
    }
}
