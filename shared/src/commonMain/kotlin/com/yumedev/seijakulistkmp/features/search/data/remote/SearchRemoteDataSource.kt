package com.yumedev.seijakulistkmp.features.search.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSortOrder
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult

enum class MediaSeasonParam {
    WINTER,
    SPRING,
    SUMMER,
    FALL
}

data class MediaQueryParams(
    val mediaType: MediaType?,
    val search: String? = null,
    val genres: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val minEpisodes: Int? = null,
    val season: MediaSeasonParam? = null,
    val seasonYear: Int? = null,
    val filters: SearchFilters = SearchFilters(),
    val sort: List<MediaSortOrder> = emptyList(),
    val excludeAdult: Boolean = true
)

interface SearchRemoteDataSource {
    suspend fun searchMedia(params: MediaQueryParams, page: Int, perPage: Int): SearchPage<MediaSearchResult>
    suspend fun searchAll(query: String, filters: SearchFilters, perSection: Int, excludeAdult: Boolean): UnifiedSearchResult
    suspend fun searchCharacters(query: String, page: Int, perPage: Int): SearchPage<CharacterSearchResult>
    suspend fun airingBetween(startEpochSeconds: Int, endEpochSeconds: Int, page: Int, perPage: Int): SearchPage<MediaSearchResult>
    suspend fun trending(mediaType: MediaType, perPage: Int, excludeAdult: Boolean): TrendingResult
}
