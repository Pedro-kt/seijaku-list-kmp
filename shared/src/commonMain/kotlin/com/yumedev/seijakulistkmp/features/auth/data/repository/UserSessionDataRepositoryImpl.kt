package com.yumedev.seijakulistkmp.features.auth.data.repository

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.sync.CloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.remote.AchievementsCloudSync
import com.yumedev.seijakulistkmp.features.auth.data.local.UserDataCleanupLocalDataSource
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteEpisodeDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteEpisodeEntity
import com.yumedev.seijakulistkmp.features.detail.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.detail.data.remote.FirestoreFavoriteEpisodeDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import com.yumedev.seijakulistkmp.features.profile.domain.repository.ProfileRepository
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.Clock

class UserSessionDataRepositoryImpl(
    private val authRepository: AuthRepository,
    private val syncScheduler: MediaListSyncScheduler,
    private val favoriteEpisodeDao: FavoriteEpisodeDao,
    private val favoriteEpisodeRemoteDataSource: FirestoreFavoriteEpisodeDataSource,
    private val cleanupLocalDataSource: UserDataCleanupLocalDataSource,
    private val profileRepository: ProfileRepository,
    private val cloudPendingWritesMonitor: CloudPendingWritesMonitor,
    private val settings: Settings,
    private val achievementsCloudSync: AchievementsCloudSync,
    private val achievementsWriteLock: AchievementsWriteLock,
    private val favoriteMediaRepository: FavoriteMediaRepository
) : UserSessionDataRepository {

    override suspend fun uploadPendingChanges(): Int {
        val user = authRepository.getCurrentUserSync() ?: return 0

        val allWritesConfirmed = withTimeoutOrNull(UPLOAD_TIMEOUT_MS) {
            coroutineScope {
                launch { syncScheduler.flush() }
                launch { uploadPendingFavorites(user.uid) }
                launch { uploadPendingAchievements(user.uid) }
                launch { uploadPendingFavoriteMedia() }
            }
            awaitCloudPendingWrites()
            true
        } ?: false

        val localPending = syncScheduler.pendingCount() +
            favoriteEpisodeDao.getUnsyncedByUser(user.uid).size +
            achievementsCloudSync.pendingCount(user.uid) +
            favoriteMediaRepository.pendingCount()
        return if (allWritesConfirmed) localPending else maxOf(localPending, 1)
    }

    override suspend fun clearLocalUserData() {
        syncScheduler.withSyncLocked {
            achievementsWriteLock.withLock {
                cleanupLocalDataSource.clearUserData()
            }
        }
        profileRepository.ensureLocalProfileExists().getOrThrow()
    }

    override suspend fun <T> withSyncPaused(block: suspend () -> T): T =
        syncScheduler.withSyncLocked(block)

    override fun isWipePending(): Boolean = settings.getBoolean(KEY_PENDING_USER_DATA_WIPE, false)

    override fun setWipePending(pending: Boolean) {
        settings.putBoolean(KEY_PENDING_USER_DATA_WIPE, pending)
    }

    private suspend fun awaitCloudPendingWrites() {
        try {
            cloudPendingWritesMonitor.awaitPendingWrites()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private suspend fun uploadPendingFavorites(uid: String) = coroutineScope {
        favoriteEpisodeDao.getUnsyncedByUser(uid)
            .map { entity -> async { uploadFavorite(uid, entity) } }
            .awaitAll()
    }

    private suspend fun uploadPendingAchievements(uid: String) {
        try {
            achievementsCloudSync.sync(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private suspend fun uploadPendingFavoriteMedia() {
        try {
            favoriteMediaRepository.uploadPending()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private suspend fun uploadFavorite(uid: String, entity: FavoriteEpisodeEntity) {
        try {
            val result = favoriteEpisodeRemoteDataSource.saveEpisode(uid, entity.toDomain().toDto())
            if (result is Result.Success) {
                favoriteEpisodeDao.markSynced(entity.id, Clock.System.now().toEpochMilliseconds())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private companion object {
        const val UPLOAD_TIMEOUT_MS = 10_000L
        const val KEY_PENDING_USER_DATA_WIPE = "pending_user_data_wipe"
    }
}
