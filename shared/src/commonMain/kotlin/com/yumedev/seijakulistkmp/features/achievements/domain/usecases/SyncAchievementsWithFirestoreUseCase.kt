package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toEntity
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.datetime.Clock

class SyncAchievementsWithFirestoreUseCase(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val userAchievementDao: UserAchievementDao,
    private val userLevelDao: UserLevelDao,
    private val firestoreDataSource: FirestoreAchievementsDataSource,
    private val achievementsRepository: AchievementsRepository,
    private val recalculateAchievementsUseCase: RecalculateAchievementsUseCase
) {
    suspend operator fun invoke(): Result<SyncResult> {
        val currentUser = getCurrentUser().first()
            ?: return Result.Failure(Exception("User not authenticated"))

        val uid = currentUser.uid

        try {
            val achievementsWithDifferentUserId = userAchievementDao.getAllExceptUser(uid)
            if (achievementsWithDifferentUserId.isNotEmpty()) {
                val existingAchievementsForUser = userAchievementDao.getAllByUser(uid)
                val existingIds = existingAchievementsForUser.map { it.achievementId }.toSet()

                achievementsWithDifferentUserId.forEach { oldAchievement ->
                    if (oldAchievement.achievementId in existingIds) {
                        userAchievementDao.deleteById(oldAchievement.id)
                    } else {
                        val migratedAchievement = oldAchievement.copy(
                            id = 0,
                            userId = uid,
                            needsSync = true,
                            isSynced = false
                        )
                        userAchievementDao.insertUserAchievement(migratedAchievement)
                        userAchievementDao.deleteById(oldAchievement.id)
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Error migrating achievements: ${e.message}")
        }

        try {
            achievementsRepository.seedAchievementsIfNeeded()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Error seeding achievements: ${e.message}")
        }

        val allAchievementsInDb = achievementsRepository.getAllAchievements().firstOrNull() ?: emptyList()
        val validAchievementIds = allAchievementsInDb.map { it.id }.toSet()

        val localAchievements = userAchievementDao.getAllByUser(uid)

        val firestoreResult = firestoreDataSource.getAllAchievements(uid)
        if (firestoreResult is Result.Failure) {
            return Result.Failure(firestoreResult.exception)
        }

        val firestoreAchievements = (firestoreResult as Result.Success).data
            .filter { it.achievementId in validAchievementIds }

        val localAchievementsMap = localAchievements.associateBy { it.achievementId }
        val firestoreAchievementsMap = firestoreAchievements.associateBy { it.achievementId }

        var downloaded = 0
        var uploaded = 0
        var merged = 0

        try {
            firestoreAchievementsMap.forEach { (achievementId, cloudAchievement) ->
                try {
                    val localAchievement = localAchievementsMap[achievementId]

                    when {
                        !cloudAchievement.isUnlocked -> Unit

                        localAchievement == null -> {
                            val entityToInsert = cloudAchievement.toEntity(id = 0, userId = uid)
                            userAchievementDao.insertUserAchievement(entityToInsert)
                            downloaded++
                        }

                        shouldUseCloudVersion(cloudAchievement, localAchievement) -> {
                            val entityToUpdate = cloudAchievement.toEntity(id = localAchievement.id, userId = uid)
                            userAchievementDao.updateUserAchievement(entityToUpdate)
                            merged++
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
        }

        localAchievementsMap.forEach { (achievementId, localAchievement) ->
            val cloudAchievement = firestoreAchievementsMap[achievementId]

            when {
                !localAchievement.isUnlocked -> Unit

                cloudAchievement == null -> {
                    val dto = localAchievement.toDto()
                    val saveResult = firestoreDataSource.saveAchievement(uid, dto)

                    if (saveResult is Result.Success) {
                        val updatedEntity = localAchievement.copy(
                            isSynced = true,
                            needsSync = false,
                            updatedAt = Clock.System.now().toEpochMilliseconds()
                        )
                        userAchievementDao.updateUserAchievement(updatedEntity)
                        uploaded++
                    }
                }

                shouldUseLocalVersion(localAchievement, cloudAchievement) -> {
                    val dto = localAchievement.toDto()
                    val saveResult = firestoreDataSource.saveAchievement(uid, dto)

                    if (saveResult is Result.Success) {
                        val updatedEntity = localAchievement.copy(
                            isSynced = true,
                            needsSync = false,
                            updatedAt = Clock.System.now().toEpochMilliseconds()
                        )
                        userAchievementDao.updateUserAchievement(updatedEntity)
                        merged++
                    }
                }
            }
        }

        try {
            achievementsRepository.initializeUserAchievements(uid)

            // Verify what was stored
            val verifyLocalAchievements = userAchievementDao.getAllByUser(uid)
            val unlockedInDb = verifyLocalAchievements.count { it.isUnlocked }
            val lockedInDb = verifyLocalAchievements.count { !it.isUnlocked }
            verifyLocalAchievements.take(5).forEach {
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }

        recalculateAchievementsUseCase(userId = uid, notifyUser = false)

        try {
            val localLevel = userLevelDao.getUserLevel(uid).firstOrNull()
            val firestoreLevelResult = firestoreDataSource.getUserLevel(uid)

            when {
                firestoreLevelResult is Result.Success -> {
                    val firestoreLevel = firestoreLevelResult.data

                    when {
                        localLevel == null && firestoreLevel != null -> {
                            userLevelDao.insertUserLevel(firestoreLevel.toEntity())
                        }
                        localLevel != null && firestoreLevel == null -> {
                            val levelDto = localLevel.toDto()
                            firestoreDataSource.saveUserLevel(uid, levelDto)
                        }
                        localLevel != null && firestoreLevel != null -> {
                            if (firestoreLevel.updatedAt > localLevel.updatedAt) {
                                userLevelDao.insertUserLevel(firestoreLevel.toEntity())
                            } else if (localLevel.updatedAt > firestoreLevel.updatedAt) {
                                val levelDto = localLevel.toDto()
                                firestoreDataSource.saveUserLevel(uid, levelDto)
                            }
                        }
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Error syncing user level: ${e.message}")
        }

        return Result.Success(
            SyncResult(
                downloaded = downloaded,
                uploaded = uploaded,
                merged = merged,
                total = localAchievements.size + downloaded
            )
        )
    }

    private fun shouldUseCloudVersion(
        cloud: com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto,
        local: com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
    ): Boolean {
        if (!cloud.isUnlocked && local.isUnlocked) return false
        if (cloud.isUnlocked && !local.isUnlocked) return true

        val cloudSyncedAt = cloud.syncedAt ?: cloud.updatedAt
        return cloudSyncedAt > local.updatedAt
    }

    private fun shouldUseLocalVersion(
        local: com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity,
        cloud: com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto
    ): Boolean {
        if (local.isUnlocked && !cloud.isUnlocked) return true
        if (!local.isUnlocked && cloud.isUnlocked) return false

        if (!local.isSynced || local.needsSync) return true

        val cloudSyncedAt = cloud.syncedAt ?: cloud.updatedAt
        return local.updatedAt > cloudSyncedAt
    }

    data class SyncResult(
        val downloaded: Int,
        val uploaded: Int,
        val merged: Int,
        val total: Int
    )
}
