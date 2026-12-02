package com.yumedev.seijakulistkmp.features.tracking.data.sync

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListMediaLookupDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.Clock

class MalIdBackfillScheduler(
    private val mediaListDao: MediaListDao,
    private val lookupDataSource: AniListMediaLookupDataSource,
    private val syncScheduler: MediaListSyncScheduler
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private val backgroundRunMutex = Mutex()

    suspend fun completeMissing(type: MediaType, timeoutMs: Long? = null): Int =
        execute(type, timeoutMs, batchDelayMs = 0L)

    fun runInBackground() {
        scope.launch {
            if (!backgroundRunMutex.tryLock()) return@launch
            try {
                BACKGROUND_TYPES.forEach { type ->
                    try {
                        execute(type, timeoutMs = null, batchDelayMs = BACKGROUND_BATCH_DELAY_MS)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        return@forEach
                    }
                }
            } finally {
                backgroundRunMutex.unlock()
            }
        }
    }

    private suspend fun execute(type: MediaType, timeoutMs: Long?, batchDelayMs: Long): Int {
        val progress = BackfillProgress()
        try {
            if (timeoutMs == null) {
                mutex.withLock { process(type, batchDelayMs, progress) }
            } else {
                withTimeoutOrNull(timeoutMs) {
                    mutex.withLock { process(type, batchDelayMs, progress) }
                }
            }
        } finally {
            if (progress.markedForSync > 0) {
                syncScheduler.flushInBackground()
            }
        }
        return progress.completed
    }

    private suspend fun process(type: MediaType, batchDelayMs: Long, progress: BackfillProgress) {
        syncScheduler.prepare()
        val now = Clock.System.now().toEpochMilliseconds()
        val pending = mediaListDao.getEntriesPendingMalLookup(
            mediaType = type.name,
            recheckBefore = now - RECHECK_INTERVAL_MS,
            limit = MAX_ENTRIES_PER_RUN
        )
        if (pending.isEmpty()) return

        pending.chunked(LOOKUP_BATCH_SIZE).forEachIndexed { batchIndex, batch ->
            if (batchIndex > 0 && batchDelayMs > 0) delay(batchDelayMs)

            val mediaIds = batch.map { it.mediaId }.distinct()
            val found = lookupDataSource.findByIds(mediaIds, type).associateBy { it.id }
            val checkedAt = Clock.System.now().toEpochMilliseconds()

            mediaIds.forEach { mediaId ->
                val idMal = found[mediaId]?.idMal?.takeIf { it > 0 }
                if (idMal != null) {
                    mediaListDao.updateMalLookup(
                        mediaId = mediaId,
                        mediaType = type.name,
                        idMal = idMal,
                        checkedAt = checkedAt,
                        markNeedsSync = true
                    )
                    progress.completed++
                    progress.markedForSync++
                } else {
                    mediaListDao.updateMalLookup(
                        mediaId = mediaId,
                        mediaType = type.name,
                        idMal = null,
                        checkedAt = checkedAt,
                        markNeedsSync = false
                    )
                }
            }
        }
    }

    private class BackfillProgress {
        var completed: Int = 0
        var markedForSync: Int = 0
    }

    private companion object {
        const val RECHECK_INTERVAL_MS = 30L * 24 * 60 * 60 * 1000
        const val MAX_ENTRIES_PER_RUN = 500
        const val LOOKUP_BATCH_SIZE = 50
        const val BACKGROUND_BATCH_DELAY_MS = 2_000L
        val BACKGROUND_TYPES = listOf(MediaType.ANIME, MediaType.MANGA)
    }
}
