package com.yumedev.seijakulistkmp.features.search.domain.model

import com.yumedev.seijakulistkmp.core.domain.model.MediaType

enum class SearchScope {
    ALL,
    ANIME,
    MANGA,
    CHARACTERS
}

enum class QuickSearchKind {
    CURRENT_SEASON,
    AIRING_TODAY,
    TOP,
    RANDOM,
    RELEASING,
    POPULAR
}

enum class AnimeSeason {
    WINTER,
    SPRING,
    SUMMER,
    FALL;

    companion object {
        fun fromMonth(monthNumber: Int): AnimeSeason = when (monthNumber) {
            in 1..3 -> WINTER
            in 4..6 -> SPRING
            in 7..9 -> SUMMER
            else -> FALL
        }
    }
}

enum class MediaSortOrder {
    SEARCH_MATCH,
    POPULARITY_DESC,
    TRENDING_DESC,
    SCORE_DESC
}

data class SearchFilters(
    val status: String? = null,
    val format: String? = null,
    val minScore: Int? = null
) {
    val activeCount: Int
        get() = listOfNotNull(status, format, minScore).size

    val isEmpty: Boolean
        get() = activeCount == 0
}

sealed interface SearchRequest {
    val filters: SearchFilters

    data class Text(
        val query: String,
        val scope: SearchScope,
        override val filters: SearchFilters = SearchFilters()
    ) : SearchRequest

    data class Genres(
        val genres: List<String>,
        val tags: List<String>,
        val mediaType: MediaType,
        override val filters: SearchFilters = SearchFilters()
    ) : SearchRequest

    data class MinEpisodes(
        val minEpisodes: Int,
        override val filters: SearchFilters = SearchFilters()
    ) : SearchRequest

    data class Quick(
        val kind: QuickSearchKind,
        val mediaType: MediaType,
        override val filters: SearchFilters = SearchFilters()
    ) : SearchRequest
}

fun SearchRequest.withFilters(filters: SearchFilters): SearchRequest = when (this) {
    is SearchRequest.Text -> copy(filters = filters)
    is SearchRequest.Genres -> copy(filters = filters)
    is SearchRequest.MinEpisodes -> copy(filters = filters)
    is SearchRequest.Quick -> copy(filters = filters)
}

fun SearchRequest.resultMediaType(): MediaType? = when (this) {
    is SearchRequest.Text -> when (scope) {
        SearchScope.ANIME -> MediaType.ANIME
        SearchScope.MANGA -> MediaType.MANGA
        else -> null
    }
    is SearchRequest.Genres -> mediaType
    is SearchRequest.MinEpisodes -> MediaType.ANIME
    is SearchRequest.Quick -> when (kind) {
        QuickSearchKind.CURRENT_SEASON, QuickSearchKind.AIRING_TODAY -> MediaType.ANIME
        else -> mediaType
    }
}

data class MediaSearchResult(
    val id: Int,
    val idMal: Int?,
    val mediaType: MediaType,
    val title: String,
    val nativeTitle: String?,
    val coverUrl: String,
    val averageScore: Int?,
    val year: Int?,
    val format: String?,
    val status: String?,
    val episodes: Int?,
    val chapters: Int?,
    val volumes: Int?,
    val genres: List<String>,
    val isAdult: Boolean
)

data class CharacterAppearance(
    val mediaId: Int,
    val title: String,
    val mediaType: MediaType?,
    val role: String?
)

data class CharacterSearchResult(
    val id: Int,
    val name: String,
    val nativeName: String?,
    val imageUrl: String,
    val appearances: List<CharacterAppearance>
)

data class SearchPage<T>(
    val items: List<T>,
    val page: Int,
    val hasNextPage: Boolean,
    val fromCache: Boolean = false
)

data class UnifiedSearchResult(
    val anime: List<MediaSearchResult>,
    val manga: List<MediaSearchResult>,
    val characters: List<CharacterSearchResult>,
    val hasMoreAnime: Boolean,
    val hasMoreManga: Boolean,
    val hasMoreCharacters: Boolean,
    val fromCache: Boolean = false
) {
    val isEmpty: Boolean
        get() = anime.isEmpty() && manga.isEmpty() && characters.isEmpty()
}

data class TrendingMedia(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val coverUrl: String,
    val averageScore: Int?,
    val isAdult: Boolean
)

data class TrendingResult(
    val items: List<TrendingMedia>,
    val fromCache: Boolean
)

data class RecentSearch(
    val id: Long,
    val query: String,
    val scope: SearchScope,
    val timestamp: Long
)
