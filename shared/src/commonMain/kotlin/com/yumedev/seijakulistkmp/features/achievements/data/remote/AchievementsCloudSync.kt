package com.yumedev.seijakulistkmp.features.achievements.data.remote

import com.yumedev.seijakulistkmp.core.analytics.AnalyticsEvents
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.common.ApplicationScope
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.Clock
import kotlin.coroutines.cancellation.CancellationException

class AchievementsCloudSync(
    private val remote: FirestoreAchievementsDataSource,
    private val store: AchievementsLocalStore,
    private val userAchievementDao: UserAchievementDao,
    private val writeLock: AchievementsWriteLock,
    private val userIdProvider: AchievementsUserIdProvider,
    private val analytics: AnalyticsManager,
    private val applicationScope: ApplicationScope,
    private val featureFlag: AchievementsFeatureFlag
) {
    private val syncMutex = Mutex()

    fun requestSync() {
        applicationScope.launch {
            try {
                val uid = userIdProvider.current()
                if (uid != AchievementsUserIdProvider.GUEST_USER_ID) sync(uid)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@launch
            }
        }
    }

    suspend fun pendingCount(uid: String): Int =
        if (featureFlag.enabled.value) userAchievementDao.countPendingUpload(uid) else 0

    suspend fun sync(uid: String): Result<Unit> = syncMutex.withLock sync@{
        if (!featureFlag.enabled.value) return@sync Result.Success(Unit)
        val download = withTimeoutOrNull(NETWORK_TIMEOUT_MS) { remote.fetchAllFromServer(uid) }
        if (download !is Result.Success) {
            logError(STAGE_DOWNLOAD)
            return@sync Result.Failure(Exception("Could not read achievements from server"))
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val prepared = writeLock.withLock prepare@{
            if (userIdProvider.current() != uid) return@prepare null
            val catalog = store.catalog()
            if (catalog.isEmpty()) return@prepare null
            store.mergeRemote(uid, download.data, catalog, now)
            val level = store.refreshLevel(uid, catalog.size, now)
            userAchievementDao.getPendingUpload(uid) to level
        } ?: return@sync Result.Failure(Exception("Achievements not ready for $uid"))

        val (pending, level) = prepared
        val upload = withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
            remote.upload(uid, pending.map { it.toDto(syncedAt = now) }, level.toDto())
        }
        if (upload !is Result.Success) {
            logError(STAGE_UPLOAD)
            return@sync Result.Failure(Exception("Could not upload achievements"))
        }

        if (pending.isNotEmpty()) {
            writeLock.withLock { userAchievementDao.markUploaded(pending.map { it.id }) }
        }
        Result.Success(Unit)
    }

    private fun logError(stage: String) {
        analytics.logEvent(AnalyticsEvents.ACHIEVEMENT_SYNC_ERROR, mapOf("stage" to stage))
    }

    private companion object {
        const val NETWORK_TIMEOUT_MS = 20_000L
        const val STAGE_DOWNLOAD = "download"
        const val STAGE_UPLOAD = "upload"
    }
}
