package com.yumedev.seijakulistkmp.features.tracking.data.sync

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.tracking.data.remote.FirestoreMediaListDataSource
import com.yumedev.seijakulistkmp.features.tracking.data.remote.mapper.toDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

class MediaListSyncScheduler(
    private val mediaListDao: MediaListDao,
    private val authRepository: AuthRepository,
    private val firestoreDataSource: FirestoreMediaListDataSource,
    private val settings: Settings
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val flushMutex = Mutex()
    private val prepareMutex = Mutex()
    private val timerMutex = Mutex()
    private var timerJob: Job? = null
    private var isPrepared = false

    suspend fun prepare() {
        if (isPrepared) return
        prepareMutex.withLock {
            if (isPrepared) return
            if (!settings.getBoolean(KEY_LEGACY_FLAGS_CLEARED, false)) {
                mediaListDao.markAllAsSynced()
                settings.putBoolean(KEY_LEGACY_FLAGS_CLEARED, true)
            }
            isPrepared = true
        }
    }

    fun requestSync() {
        scope.launch {
            timerMutex.withLock {
                timerJob?.cancel()
                timerJob = scope.launch {
                    delay(SYNC_DELAY_MS)
                    flushInBackground()
                }
            }
        }
    }

    fun requestRemoteDelete(mediaId: Int, mediaType: MediaType) {
        scope.launch {
            try {
                val user = authRepository.getCurrentUserSync() ?: return@launch
                firestoreDataSource.deleteEntry(user.uid, "${mediaId}_${mediaType.name}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@launch
            }
        }
    }

    fun flushInBackground() {
        scope.launch { flush() }
    }

    suspend fun flush(): Int = flushMutex.withLock {
        prepare()
        val user = authRepository.getCurrentUserSync() ?: return@withLock 0
        val pending = mediaListDao.getUnsyncedEntries()
        var uploaded = 0
        for (entity in pending) {
            if (uploadEntry(user.uid, entity)) {
                uploaded++
            }
        }
        uploaded
    }

    suspend fun pendingCount(): Int = mediaListDao.countUnsyncedEntries()

    suspend fun <T> withSyncLocked(block: suspend () -> T): T {
        timerMutex.withLock {
            timerJob?.cancel()
            timerJob = null
        }
        return flushMutex.withLock { block() }
    }

    private suspend fun uploadEntry(uid: String, entity: MediaListEntryEntity): Boolean {
        return try {
            val entry = entity.toDomain()
            val firestoreId = "${entry.mediaId}_${entry.mediaType.name}"
            val result = withTimeoutOrNull(UPLOAD_TIMEOUT_MS) {
                firestoreDataSource.saveEntry(uid, entry.toDto(firestoreId))
            }
            if (result !is Result.Success) {
                return false
            }

            val current = mediaListDao.getEntryById(entity.id)
            when {
                current == null -> {
                    firestoreDataSource.deleteEntry(uid, firestoreId)
                    false
                }
                current.updatedAt == entity.updatedAt -> {
                    mediaListDao.markAsSynced(entity.id)
                    true
                }
                else -> false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private companion object {
        const val SYNC_DELAY_MS = 60_000L
        const val UPLOAD_TIMEOUT_MS = 15_000L
        const val KEY_LEGACY_FLAGS_CLEARED = "media_list_sync_flags_cleared_v1"
    }
}
