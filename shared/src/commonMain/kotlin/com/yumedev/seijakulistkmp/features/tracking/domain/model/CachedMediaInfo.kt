package com.yumedev.seijakulistkmp.features.tracking.domain.model

data class CachedMediaInfo(
    val title: String,
    val coverImage: String?,
    val totalEpisodes: Int?,
    val totalChapters: Int?,
    val totalVolumes: Int?,
    val mediaStatus: String? = null,
    val format: String? = null,
    val startYear: Int? = null,
    val genres: List<String>? = null,
    val studios: List<String>? = null
)
