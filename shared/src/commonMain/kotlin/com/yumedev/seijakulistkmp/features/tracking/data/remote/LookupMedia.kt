package com.yumedev.seijakulistkmp.features.tracking.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.data.remote.graphql.GetMediaBatchQuery
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo

data class LookupMedia(
    val id: Int,
    val idMal: Int?,
    val mediaInfo: CachedMediaInfo
)

internal fun GetMediaBatchQuery.Medium.toLookupMedia(type: MediaType): LookupMedia {
    val isAnime = type == MediaType.ANIME
    val displayTitle = title?.english ?: title?.romaji ?: title?.native ?: "Unknown"
    val coverUrl = coverImage?.extraLarge ?: coverImage?.large ?: coverImage?.medium
    val mainStudios = if (isAnime) mainStudioNames(studios?.edges) else emptyList()

    return LookupMedia(
        id = id,
        idMal = idMal,
        mediaInfo = CachedMediaInfo(
            title = displayTitle,
            coverImage = coverUrl,
            totalEpisodes = if (isAnime) episodes else null,
            totalChapters = if (isAnime) null else chapters,
            totalVolumes = if (isAnime) null else volumes,
            mediaStatus = status?.rawValue,
            format = format?.rawValue,
            startYear = if (isAnime) seasonYear ?: startDate?.year else startDate?.year,
            genres = genres?.filterNotNull() ?: emptyList(),
            studios = mainStudios
        )
    )
}

internal fun mainStudioNames(edges: List<GetMediaBatchQuery.Edge?>?): List<String> =
    edges.orEmpty()
        .filter { it?.isMain == true }
        .mapNotNull { it?.node?.name }
        .distinct()
