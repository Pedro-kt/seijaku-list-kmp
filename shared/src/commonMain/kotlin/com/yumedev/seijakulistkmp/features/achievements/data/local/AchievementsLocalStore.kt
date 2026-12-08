package com.yumedev.seijakulistkmp.features.achievements.data.local

import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementCategoryDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainList
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics

class AchievementsLocalStore(
    private val achievementDao: AchievementDao,
    private val achievementCategoryDao: AchievementCategoryDao,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao,
    private val requirementEngine: RequirementEngine
) {

    suspend fun seedCatalog() {
        achievementCategoryDao.insertCategories(AchievementsSeed.categories)
        achievementDao.insertAchievements(AchievementsSeed.achievements)
        achievementDao.deleteNotIn(AchievementsSeed.achievements.map { it.id })
        achievementCategoryDao.deleteNotIn(AchievementsSeed.categories.map { it.id })
    }

    suspend fun catalog(): List<Achievement> = achievementDao.getAllSync().toDomainList()

    suspend fun ensureUserRows(userId: String, catalog: List<Achievement>, now: Long) {
        val existingIds = userAchievementDao.getAllByUser(userId).map { it.achievementId }.toSet()
        val missing = catalog
            .filter { it.id !in existingIds }
            .map { achievement ->
                UserAchievementEntity(
                    userId = userId,
                    achievementId = achievement.id,
                    currentValue = 0,
                    targetValue = requirementEngine.targetValue(achievement.requirement),
                    isUnlocked = false,
                    unlockedAt = null,
                    lastCheckedAt = now,
                    createdAt = now,
                    updatedAt = now,
                    isSynced = false,
                    needsSync = false
                )
            }
        if (missing.isNotEmpty()) {
            userAchievementDao.insertAllIgnore(missing)
        }
    }

    suspend fun applyEvaluation(
        userId: String,
        catalog: List<Achievement>,
        metrics: UserMetrics,
        now: Long
    ): List<Achievement> {
        ensureUserRows(userId, catalog, now)
        val rows = userAchievementDao.getAllByUser(userId).associateBy { it.achievementId }

        val toUnlock = mutableListOf<Pair<Achievement, Int>>()
        val updates = mutableListOf<UserAchievementEntity>()

        for (achievement in catalog) {
            val row = rows[achievement.id] ?: continue
            val target = requirementEngine.targetValue(achievement.requirement)

            if (row.isUnlocked) {
                if (row.targetValue != target) {
                    updates += row.copy(targetValue = target, currentValue = target)
                }
                continue
            }

            if (requirementEngine.evaluate(achievement.requirement, metrics)) {
                toUnlock += achievement to target
                continue
            }

            val current = requirementEngine.getCurrentValue(achievement.requirement, metrics)
            if (row.currentValue != current || row.targetValue != target) {
                updates += row.copy(
                    currentValue = current,
                    targetValue = target,
                    lastCheckedAt = now,
                    updatedAt = now
                )
            }
        }

        if (updates.isNotEmpty()) {
            userAchievementDao.updateAll(updates)
        }

        val unlocked = toUnlock.filter { (achievement, target) ->
            userAchievementDao.markUnlocked(
                userId = userId,
                achievementId = achievement.id,
                targetValue = target,
                unlockedAt = now,
                now = now
            ) == 1
        }.map { it.first }

        refreshLevel(userId, catalog.size, now)
        return unlocked
    }

    suspend fun refreshLevel(userId: String, totalAchievements: Int, now: Long): UserLevelEntity {
        val points = userAchievementDao.sumUnlockedPoints(userId)
        val unlockedCount = userAchievementDao.countUnlocked(userId)
        val existing = userLevelDao.getUserLevelSync(userId)
        val derived = UserLevelEntity(
            userId = userId,
            currentLevel = UserLevelCalculator.calculateLevel(points),
            totalPoints = points,
            achievementsUnlocked = unlockedCount,
            totalAchievements = totalAchievements,
            updatedAt = now
        )
        if (existing != null && existing.copy(updatedAt = now) == derived) return existing
        userLevelDao.upsert(derived)
        return derived
    }

    suspend fun mergeGuestInto(uid: String, catalog: List<Achievement>, now: Long) {
        val guestId = AchievementsUserIdProvider.GUEST_USER_ID
        if (uid == guestId) return

        val guestUnlocked = userAchievementDao.getAllByUser(guestId).filter { it.isUnlocked }
        if (guestUnlocked.isNotEmpty()) {
            ensureUserRows(uid, catalog, now)
            guestUnlocked.forEach { guest ->
                val unlockedAt = guest.unlockedAt ?: now
                val unlockedNow = userAchievementDao.markUnlocked(
                    userId = uid,
                    achievementId = guest.achievementId,
                    targetValue = guest.targetValue,
                    unlockedAt = unlockedAt,
                    now = now
                ) == 1
                if (!unlockedNow && userAchievementDao.keepEarliestUnlock(uid, guest.achievementId, unlockedAt) == 1) {
                    userAchievementDao.markNeedsUpload(uid, guest.achievementId)
                }
            }
        }

        clearUser(guestId)
        refreshLevel(uid, catalog.size, now)
    }

    suspend fun mergeRemote(uid: String, remote: List<UserAchievementDto>, catalog: List<Achievement>, now: Long) {
        ensureUserRows(uid, catalog, now)
        val validIds = catalog.map { it.id }.toSet()
        val rows = userAchievementDao.getAllByUser(uid).associateBy { it.achievementId }
        val remoteUnlocked = remote
            .filter { it.isUnlocked && it.achievementId in validIds }
            .associateBy { it.achievementId }

        remoteUnlocked.values.forEach { dto ->
            val row = rows[dto.achievementId] ?: return@forEach
            val remoteAt = dto.unlockedAt ?: dto.updatedAt.takeIf { it > 0 } ?: now
            if (row.isUnlocked) {
                userAchievementDao.keepEarliestUnlock(uid, dto.achievementId, remoteAt)
            } else {
                userAchievementDao.applyRemoteUnlock(uid, dto.achievementId, remoteAt, now)
            }
        }

        rows.values.filter { it.isUnlocked }.forEach { row ->
            val remoteAt = remoteUnlocked[row.achievementId]?.unlockedAt
            val localAt = row.unlockedAt
            val missingInCloud = row.achievementId !in remoteUnlocked
            val localIsEarlier = localAt != null && (remoteAt == null || localAt < remoteAt)
            if (missingInCloud || localIsEarlier) {
                userAchievementDao.markNeedsUpload(uid, row.achievementId)
            }
        }

        refreshLevel(uid, catalog.size, now)
    }

    suspend fun clearUser(userId: String) {
        userAchievementDao.deleteAllForUser(userId)
        userLevelDao.deleteForUser(userId)
    }
}
