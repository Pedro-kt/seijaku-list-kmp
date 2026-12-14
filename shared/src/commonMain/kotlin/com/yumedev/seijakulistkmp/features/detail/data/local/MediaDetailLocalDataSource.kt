package com.yumedev.seijakulistkmp.features.detail.data.local

import com.yumedev.seijakulistkmp.core.domain.model.MediaType as CoreMediaType
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.MediaDetailCacheDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.MediaDetailCacheEntity
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json

interface MediaDetailLocalDataSource {
    suspend fun get(id: Int, type: MediaType): MediaDetail?
    suspend fun save(detail: MediaDetail)
    suspend fun fromListEntry(id: Int, type: MediaType): MediaDetail?
}

class RoomMediaDetailLocalDataSource(
    private val dao: MediaDetailCacheDao,
    private val mediaListRepository: MediaListRepository,
    private val json: Json,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : MediaDetailLocalDataSource {

    override suspend fun get(id: Int, type: MediaType): MediaDetail? {
        val entity = dao.get(id, type.name) ?: return null
        return try {
            json.decodeFromString(MediaDetail.serializer(), entity.json)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            dao.delete(id, type.name)
            null
        }
    }

    override suspend fun save(detail: MediaDetail) {
        dao.upsert(
            MediaDetailCacheEntity(
                mediaId = detail.id,
                mediaType = detail.type.name,
                json = json.encodeToString(MediaDetail.serializer(), detail.copy(isFavorite = false, isInList = false)),
                fetchedAt = now()
            )
        )
        dao.prune(MAX_CACHED_DETAILS)
    }

    override suspend fun fromListEntry(id: Int, type: MediaType): MediaDetail? {
        val entry = mediaListRepository.getEntry(id, type.toCoreType()).getOrNull() ?: return null
        val info = entry.mediaInfo ?: return null
        return MediaDetail(
            id = id,
            type = type,
            title = info.title,
            coverImageUrl = info.coverImage,
            format = info.format,
            status = info.mediaStatus,
            year = info.startYear,
            episodes = info.totalEpisodes,
            chapters = info.totalChapters,
            volumes = info.totalVolumes,
            studio = info.studios?.firstOrNull(),
            studios = info.studios.orEmpty(),
            mainStudios = info.studios.orEmpty(),
            genres = info.genres.orEmpty(),
            isInList = true,
            idMal = entry.idMal
        )
    }

    private fun MediaType.toCoreType(): CoreMediaType = when (this) {
        MediaType.ANIME -> CoreMediaType.ANIME
        MediaType.MANGA -> CoreMediaType.MANGA
    }

    companion object {
        const val MAX_CACHED_DETAILS = 100
    }
}
