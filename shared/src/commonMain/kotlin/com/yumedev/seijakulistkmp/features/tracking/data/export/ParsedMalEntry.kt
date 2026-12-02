package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus

enum class MalFileSource {
    MAL,
    SEIJAKU,
    SEIJAKU_LEGACY
}

data class ParsedMalEntry(
    val index: Int,
    val malId: Int?,
    val aniListId: Int?,
    val title: String,
    val status: MediaListStatus,
    val progress: Int,
    val progressVolumes: Int?,
    val score: Float?,
    val startDate: String?,
    val finishDate: String?,
    val repeatCount: Int,
    val notes: String?,
    val fileInfo: CachedMediaInfo,
    val fileMedia: CachedMediaInfo?,
    val lastUpdatedMs: Long?
)

data class MalParseResult(
    val mediaType: MediaType,
    val source: MalFileSource,
    val entries: List<ParsedMalEntry>
)
