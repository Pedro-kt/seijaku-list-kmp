package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlinx.datetime.Clock
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

internal fun AnimeEntry.toParsed(index: Int, source: MalFileSource): ParsedMalEntry {
    val dbId = seriesAnimedbId.toPositiveIntOrNull()
    val seijakuId = seijakuAnilistId.toPositiveIntOrNull()
    val title = seriesTitle.trim()
    val fileInfo = CachedMediaInfo(
        title = title,
        coverImage = parseUrlOrNull(seriesImage),
        totalEpisodes = seriesEpisodes.toPositiveIntOrNull(),
        totalChapters = null,
        totalVolumes = null,
        mediaStatus = seijakuMediaStatus.blankToNull(),
        format = seijakuMediaFormat.blankToNull(),
        startYear = seijakuMediaYear.toPositiveIntOrNull(),
        genres = parseJsonListOrNull(seijakuGenres),
        studios = parseJsonListOrNull(seijakuStudios)
    )
    return ParsedMalEntry(
        index = index,
        malId = if (source == MalFileSource.SEIJAKU_LEGACY) null else dbId,
        aniListId = if (source == MalFileSource.SEIJAKU_LEGACY) dbId else seijakuId,
        title = title,
        status = determineStatus(myStatus, myRewatching),
        progress = myWatchedEpisodes.toNonNegativeInt(),
        progressVolumes = null,
        score = parseSeijakuScore(seijakuScore) ?: parseScore(myScore),
        startDate = parseDateOrNull(myStartDate),
        finishDate = parseDateOrNull(myFinishDate),
        repeatCount = myTimesWatched.toNonNegativeInt(),
        notes = parseNotes(myComments, myTags),
        fileInfo = fileInfo,
        fileMedia = if (source != MalFileSource.SEIJAKU_LEGACY && seijakuId != null) fileInfo else null,
        lastUpdatedMs = parseTimestampMs(myLastUpdated)
    )
}

internal fun MangaEntry.toParsed(index: Int, source: MalFileSource): ParsedMalEntry {
    val dbId = (mangaMangadbId ?: seriesMangadbId).toPositiveIntOrNull()
    val seijakuId = seijakuAnilistId.toPositiveIntOrNull()
    val title = (mangaTitle ?: seriesTitle ?: "").trim()
    val fileInfo = CachedMediaInfo(
        title = title,
        coverImage = parseUrlOrNull(seriesImage),
        totalEpisodes = null,
        totalChapters = (mangaChapters ?: seriesChapters).toPositiveIntOrNull(),
        totalVolumes = (mangaVolumes ?: seriesVolumes).toPositiveIntOrNull(),
        mediaStatus = seijakuMediaStatus.blankToNull(),
        format = seijakuMediaFormat.blankToNull(),
        startYear = seijakuMediaYear.toPositiveIntOrNull(),
        genres = parseJsonListOrNull(seijakuGenres),
        studios = parseJsonListOrNull(seijakuStudios)
    )
    return ParsedMalEntry(
        index = index,
        malId = if (source == MalFileSource.SEIJAKU_LEGACY) null else dbId,
        aniListId = if (source == MalFileSource.SEIJAKU_LEGACY) dbId else seijakuId,
        title = title,
        status = determineStatus(myStatus, myRereading),
        progress = myReadChapters.toNonNegativeInt(),
        progressVolumes = myReadVolumes.toNonNegativeInt(),
        score = parseSeijakuScore(seijakuScore) ?: parseScore(myScore),
        startDate = parseDateOrNull(myStartDate),
        finishDate = parseDateOrNull(myFinishDate),
        repeatCount = myTimesRead.toNonNegativeInt(),
        notes = parseNotes(myComments, myTags),
        fileInfo = fileInfo,
        fileMedia = if (source != MalFileSource.SEIJAKU_LEGACY && seijakuId != null) fileInfo else null,
        lastUpdatedMs = parseTimestampMs(myLastUpdated)
    )
}

internal fun ParsedMalEntry.toLegacyEntity(mediaType: MediaType): MediaListEntryEntity {
    val timestamp = lastUpdatedMs ?: Clock.System.now().toEpochMilliseconds()
    val isAnime = mediaType == MediaType.ANIME
    return MediaListEntryEntity(
        id = 0,
        mediaId = aniListId ?: malId ?: 0,
        mediaType = mediaType.name,
        status = status.name,
        progress = progress,
        progressVolumes = if (isAnime) null else progressVolumes?.takeIf { it > 0 },
        repeatCount = repeatCount,
        score = score,
        startDate = startDate,
        finishDate = finishDate,
        notes = notes,
        priority = 0,
        createdAt = timestamp,
        updatedAt = timestamp,
        anilistEntryId = null,
        isSynced = false,
        needsSync = false,
        mediaTitle = title.takeIf { it.isNotBlank() },
        mediaCoverImage = fileInfo.coverImage,
        mediaTotalEpisodes = fileInfo.totalEpisodes,
        mediaTotalChapters = fileInfo.totalChapters,
        mediaTotalVolumes = fileInfo.totalVolumes,
        mediaStatus = null,
        idMal = malId
    )
}

private fun determineStatus(malStatus: String, isRepeating: String): MediaListStatus {
    val repeatingFlag = isRepeating.trim().lowercase()
    return if (repeatingFlag == "1" || repeatingFlag == "yes" || repeatingFlag == "true") {
        MediaListStatus.REPEATING
    } else {
        MediaListStatus.fromMALStatus(malStatus.trim())
    }
}

private fun parseScore(xmlScore: String): Float? {
    return xmlScore.trim().toFloatOrNull()?.takeIf { it > 0f }
}

private fun parseSeijakuScore(value: String?): Float? {
    return value?.trim()?.toFloatOrNull()?.takeIf { it > 0f && it <= 10f }
}

private fun parseDateOrNull(dateString: String): String? {
    val trimmed = dateString.trim()
    return when {
        trimmed.isBlank() -> null
        trimmed == "0000-00-00" -> null
        else -> trimmed
    }
}

private fun parseNotes(comments: String, tags: String): String? {
    return comments.trim().ifBlank { tags.trim() }.takeIf { it.isNotBlank() }
}

private fun parseTimestampMs(seconds: String?): Long? {
    return seconds?.trim()?.toLongOrNull()?.takeIf { it > 0 }?.times(1000)
}

private fun parseUrlOrNull(url: String): String? {
    return url.trim().takeIf { it.isNotBlank() && it.startsWith("http") }
}

private fun parseJsonListOrNull(json: String?): List<String>? {
    val trimmed = json?.trim()
    if (trimmed.isNullOrBlank()) return null
    return try {
        Json.decodeFromString<List<String>>(trimmed)
    } catch (e: Exception) {
        null
    }
}

private fun String?.blankToNull(): String? = this?.trim()?.takeIf { it.isNotBlank() }

private fun String?.toPositiveIntOrNull(): Int? = this?.trim()?.toIntOrNull()?.takeIf { it > 0 }

private fun String.toNonNegativeInt(): Int = trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
