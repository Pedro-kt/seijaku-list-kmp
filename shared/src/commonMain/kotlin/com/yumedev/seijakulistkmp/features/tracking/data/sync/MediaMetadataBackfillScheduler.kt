package com.yumedev.seijakulistkmp.features.tracking.data.sync

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListMediaLookupDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MediaMetadataBackfillScheduler(
    private val mediaListDao: MediaListDao,
    private val lookupDataSource: AniListMediaLookupDataSource,
    private val settings: Settings
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private val backgroundRunMutex = Mutex()

    fun runInBackground() {
        scope.launch {
            if (!backgroundRunMutex.tryLock()) return@launch
            try {
                val fullPass = settings.getInt(KEY_METADATA_VERSION, 0) < METADATA_VERSION
                var completed = true
                TYPES.forEach { type ->
                    val ok = runCatchingNonCancellation { mutex.withLock { process(type, fullPass) } }
                    if (!ok) completed = false
                }
                if (fullPass && completed) {
                    settings.putInt(KEY_METADATA_VERSION, METADATA_VERSION)
                }
            } finally {
                backgroundRunMutex.unlock()
            }
        }
    }

    fun requestFor(mediaId: Int, type: MediaType) {
        scope.launch {
            runCatchingNonCancellation {
                mutex.withLock {
                    val entries = mediaListDao.getMediaEntriesByIds(listOf(mediaId), type.name)
                    refresh(type, entries)
                }
            }
        }
    }

    private suspend fun process(type: MediaType, fullPass: Boolean) {
        val entries = mediaListDao.getEntriesByType(type.name)
        val pending = if (fullPass) entries else entries.filter(MediaMetadataBackfill::needsMetadata)
        pending.chunked(LOOKUP_BATCH_SIZE).forEachIndexed { index, batch ->
            if (index > 0) delay(BATCH_DELAY_MS)
            refresh(type, batch)
        }
    }

    private suspend fun refresh(type: MediaType, entries: List<MediaListEntryEntity>) {
        if (entries.isEmpty()) return
        val found = lookupDataSource.findByIds(entries.map { it.mediaId }.distinct(), type)
            .associateBy { it.id }
        if (found.isEmpty()) return
        entries.forEach { entry ->
            val metadata = MediaMetadataBackfill.resolve(entry, found[entry.mediaId]?.mediaInfo)
            mediaListDao.updateMetadata(
                mediaId = entry.mediaId,
                mediaType = entry.mediaType,
                genres = metadata.genres,
                studios = metadata.studios,
                format = metadata.format,
                totalEpisodes = metadata.totalEpisodes
            )
        }
    }

    private suspend fun runCatchingNonCancellation(block: suspend () -> Unit): Boolean {
        return try {
            block()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private companion object {
        const val KEY_METADATA_VERSION = "media_metadata_version"
        const val METADATA_VERSION = 1
        const val LOOKUP_BATCH_SIZE = 50
        const val BATCH_DELAY_MS = 2_000L
        val TYPES = listOf(MediaType.ANIME, MediaType.MANGA)
    }
}
