package com.yumedev.seijakulistkmp.features.tracking.data.mapper

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

fun MediaListEntryEntity.toDomain(): MediaListEntry {
    return MediaListEntry(
        id = id,
        mediaId = mediaId,
        mediaType = MediaType.valueOf(mediaType),
        status = MediaListStatus.valueOf(status),
        progress = progress,
        progressVolumes = progressVolumes,
        repeatCount = repeatCount,
        score = score,
        startDate = startDate,
        finishDate = finishDate,
        notes = notes,
        priority = MediaListPriority.fromValue(priority),
        createdAt = createdAt,
        updatedAt = updatedAt,
        anilistEntryId = anilistEntryId,
        isSynced = isSynced,
        needsSync = needsSync,
        mediaInfo = if (mediaTitle != null) {
            CachedMediaInfo(
                title = mediaTitle,
                coverImage = mediaCoverImage,
                totalEpisodes = mediaTotalEpisodes,
                totalChapters = mediaTotalChapters,
                totalVolumes = mediaTotalVolumes,
                mediaStatus = mediaStatus,
                format = mediaFormat,
                startYear = mediaStartYear,
                genres = mediaGenres?.let { parseGenresJson(it) },
                studios = mediaStudios?.let { parseGenresJson(it) }
            )
        } else null,
        mediaStatus = mediaStatus,
        favoritePosition = favoritePosition,
        idMal = idMal
    )
}

fun MediaListEntry.toEntity(): MediaListEntryEntity {
    return MediaListEntryEntity(
        id = id,
        mediaId = mediaId,
        mediaType = mediaType.name,
        status = status.name,
        progress = progress,
        progressVolumes = progressVolumes,
        repeatCount = repeatCount,
        score = score,
        startDate = startDate,
        finishDate = finishDate,
        notes = notes,
        priority = priority.value,
        createdAt = createdAt,
        updatedAt = updatedAt,
        anilistEntryId = anilistEntryId,
        isSynced = isSynced,
        needsSync = needsSync,
        mediaTitle = mediaInfo?.title,
        mediaCoverImage = mediaInfo?.coverImage,
        mediaTotalEpisodes = mediaInfo?.totalEpisodes,
        mediaTotalChapters = mediaInfo?.totalChapters,
        mediaTotalVolumes = mediaInfo?.totalVolumes,
        mediaStatus = mediaStatus,
        favoritePosition = favoritePosition,
        mediaFormat = mediaInfo?.format,
        mediaStartYear = mediaInfo?.startYear,
        mediaGenres = mediaInfo?.genres?.let { genresToJson(it) },
        mediaStudios = mediaInfo?.studios?.let { genresToJson(it) },
        idMal = idMal
    )
}

private fun parseGenresJson(json: String): List<String> {
    return try {
        Json.decodeFromString<List<String>>(json)
    } catch (e: Exception) {
        emptyList()
    }
}

private fun genresToJson(genres: List<String>): String {
    return try {
        Json.encodeToString(genres)
    } catch (e: Exception) {
        "[]"
    }
}
