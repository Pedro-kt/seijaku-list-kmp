package com.yumedev.seijakulistkmp.features.tracking.data.sync

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import kotlinx.serialization.json.Json

object MediaMetadataBackfill {

    val RAW_FORMATS = setOf(
        "TV", "TV_SHORT", "MOVIE", "SPECIAL", "OVA", "ONA", "MUSIC",
        "MANGA", "NOVEL", "ONE_SHOT"
    )

    private val EMPTY_LIST_JSON = Json.encodeToString(emptyList<String>())

    data class Metadata(
        val genres: String?,
        val studios: String?,
        val format: String?,
        val totalEpisodes: Int?
    )

    fun needsMetadata(entry: MediaListEntryEntity): Boolean {
        val isAnime = entry.mediaType == MediaType.ANIME.name
        val format = entry.mediaFormat
        return entry.mediaGenres == null ||
            (isAnime && entry.mediaStudios == null) ||
            (format != null && format !in RAW_FORMATS)
    }

    fun resolve(entry: MediaListEntryEntity, remote: CachedMediaInfo?): Metadata {
        val isAnime = entry.mediaType == MediaType.ANIME.name
        val localRawFormat = entry.mediaFormat?.takeIf { it in RAW_FORMATS }
        if (remote == null) {
            return Metadata(
                genres = entry.mediaGenres ?: EMPTY_LIST_JSON,
                studios = if (isAnime) entry.mediaStudios ?: EMPTY_LIST_JSON else entry.mediaStudios,
                format = localRawFormat,
                totalEpisodes = null
            )
        }
        return Metadata(
            genres = Json.encodeToString(remote.genres.orEmpty()),
            studios = if (isAnime) Json.encodeToString(remote.studios.orEmpty()) else entry.mediaStudios,
            format = remote.format?.takeIf { it in RAW_FORMATS } ?: localRawFormat,
            totalEpisodes = if (isAnime) remote.totalEpisodes else null
        )
    }
}
