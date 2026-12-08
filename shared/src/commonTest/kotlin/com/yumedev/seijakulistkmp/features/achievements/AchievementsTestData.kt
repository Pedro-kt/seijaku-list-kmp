package com.yumedev.seijakulistkmp.features.achievements

import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity

private var nextEntryId = 1L

internal fun listEntry(
    mediaId: Int,
    mediaType: String = "ANIME",
    status: String = "CURRENT",
    progress: Int = 0,
    score: Float? = null,
    finishDate: String? = null,
    totalEpisodes: Int? = null,
    format: String? = null,
    startYear: Int? = null,
    genres: String? = null,
    studios: String? = null
) = MediaListEntryEntity(
    id = nextEntryId++,
    mediaId = mediaId,
    mediaType = mediaType,
    status = status,
    progress = progress,
    score = score,
    finishDate = finishDate,
    mediaTotalEpisodes = totalEpisodes,
    mediaFormat = format,
    mediaStartYear = startYear,
    mediaGenres = genres,
    mediaStudios = studios
)
