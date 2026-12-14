package com.yumedev.seijakulistkmp.features.detail.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class MediaDetail(
    val id: Int,
    val type: MediaType,
    val title: String,
    val titleRomaji: String? = null,
    val titleNative: String? = null,
    val coverImageUrl: String? = null,
    val coverColor: String? = null,
    val bannerImageUrl: String? = null,
    val format: String? = null,
    val status: String? = null,
    val season: String? = null,
    val year: Int? = null,
    val source: String? = null,
    val countryOfOrigin: String? = null,
    val demographic: String? = null,
    val episodes: Int? = null,
    val durationMinutes: Int? = null,
    val chapters: Int? = null,
    val volumes: Int? = null,
    val startDate: FuzzyDate? = null,
    val endDate: FuzzyDate? = null,
    val averageScore: Double? = null,
    val meanScore: Int? = null,
    val popularity: Int? = null,
    val favourites: Int? = null,
    val rankingPosition: Int? = null,
    val popularityPosition: Int? = null,
    val periodRanking: MediaPeriodRanking? = null,
    val synopsis: List<SynopsisSegment> = emptyList(),
    val author: String? = null,
    val artist: String? = null,
    val studio: String? = null,
    val studios: List<String> = emptyList(),
    val mainStudios: List<String> = emptyList(),
    val genres: List<String> = emptyList(),
    val tags: List<MediaTag> = emptyList(),
    val mainCharacters: List<Character> = emptyList(),
    val episodeList: List<Episode> = emptyList(),
    val trailer: Trailer? = null,
    val externalLinks: List<ExternalLink> = emptyList(),
    val nextAiringEpisode: NextAiringEpisode? = null,
    val relations: List<MediaRelation> = emptyList(),
    val recommendations: List<MediaRecommendation> = emptyList(),
    val isFavorite: Boolean = false,
    val isInList: Boolean = false,
    val idMal: Int? = null
)

@Serializable
enum class MediaType {
    ANIME,
    MANGA
}

@Serializable
data class FuzzyDate(
    val year: Int? = null,
    val month: Int? = null,
    val day: Int? = null
)

@Serializable
data class MediaPeriodRanking(
    val rank: Int,
    val type: String,
    val season: String? = null,
    val year: Int
)

@Serializable
sealed interface SynopsisSegment {
    val text: String

    @Serializable
    data class Plain(override val text: String) : SynopsisSegment

    @Serializable
    data class Spoiler(override val text: String) : SynopsisSegment
}

@Serializable
data class MediaTag(
    val name: String,
    val rank: Int? = null,
    val isSpoiler: Boolean = false
)

@Serializable
data class MediaRelation(
    val id: Int,
    val type: MediaType,
    val title: String,
    val coverImageUrl: String? = null,
    val format: String? = null,
    val status: String? = null,
    val relationType: String
)

@Serializable
data class MediaRecommendation(
    val id: Int,
    val type: MediaType,
    val title: String,
    val coverImageUrl: String? = null,
    val format: String? = null
)

@Serializable
data class Character(
    val id: Int,
    val name: String,
    val imageUrl: String? = null,
    val role: String
)

@Serializable
data class Episode(
    val number: Int? = null,
    val title: String? = null,
    val thumbnail: String? = null,
    val url: String? = null,
    val site: String? = null,
    val duration: Int? = null,
    val isFavorite: Boolean = false
)

@Serializable
data class Trailer(
    val id: String,
    val site: String,
    val thumbnail: String? = null
)

@Serializable
data class ExternalLink(
    val id: Int,
    val url: String? = null,
    val site: String,
    val siteId: Int? = null,
    val type: String? = null,
    val language: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val notes: String? = null
)

@Serializable
data class NextAiringEpisode(
    val episode: Int,
    val airingAt: Long,
    val timeUntilAiring: Long
)
