package com.yumedev.seijakulistkmp.features.detail.presentation.model

import androidx.compose.ui.graphics.Color
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.model.SynopsisSegment

data class MediaDetailUiModel(
    val id: Int,
    val title: String,
    val titleNative: String?,
    val coverImageUrl: String?,
    val bannerImageUrl: String?,
    val type: MediaType,
    val status: String?,
    val heroMetadata: String,
    val stats: DetailStatsUiModel?,
    val nextAiringEpisode: Int?,
    val nextAiringAt: Long?,

    val synopsis: List<SynopsisSegment>,

    val informationItems: List<InformationItemUiModel>,

    val genres: List<String>,

    val tags: List<TagUiModel>,

    val characters: List<CharacterUiModel>,

    val externalLinks: List<ExternalLinkUiModel>,

    val episodesList: List<EpisodeUiModel>,
    val totalEpisodes: Int?,
    val totalChapters: Int?,
    val totalVolumes: Int?,


    val trailer: TrailerUiModel?,

    val relations: List<MediaCardUiModel>,
    val recommendations: List<MediaCardUiModel>,

    val isFavorite: Boolean = false,
    val isInList: Boolean = false
)

data class DetailStatsUiModel(
    val averageScore: String?,
    val averageScoreFraction: Float?,
    val ranking: String?,
    val periodRanking: String?,
    val popularity: String?,
    val favourites: String?
)

data class TagUiModel(
    val name: String,
    val relevance: String?,
    val isSpoiler: Boolean
)

data class InformationItemUiModel(
    val label: String,
    val value: String
)

data class CharacterUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val roleText: String
)

data class ExternalLinkUiModel(
    val id: Int,
    val url: String?,
    val siteName: String,
    val backgroundColor: Color,
    val textColor: Color,
    val iconUrl: String?,
    val isStreaming: Boolean
)

data class EpisodeUiModel(
    val key: Int,
    val displayNumber: Int?,
    val title: String?,
    val thumbnail: String?,
    val url: String?,
    val site: String?,
    val isFavorite: Boolean = false
)

data class TrailerUiModel(
    val id: String,
    val site: String,
    val thumbnail: String?
)

data class MediaCardUiModel(
    val id: Int,
    val type: MediaType,
    val title: String,
    val coverImageUrl: String?,
    val label: String?,
    val badge: String? = null,
    val badgeTone: MediaCardBadgeTone? = null
)

enum class MediaCardBadgeTone { PRIMARY, SECONDARY, TERTIARY, NEUTRAL }
