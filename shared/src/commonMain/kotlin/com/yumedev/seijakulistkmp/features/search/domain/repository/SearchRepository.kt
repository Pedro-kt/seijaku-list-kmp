package com.yumedev.seijakulistkmp.features.search.domain.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult

interface SearchRepository {
    suspend fun searchAll(
        query: String,
        filters: SearchFilters,
        perSection: Int,
        includeAdult: Boolean
    ): Result<UnifiedSearchResult>

    suspend fun searchMedia(
        request: SearchRequest,
        page: Int,
        includeAdult: Boolean
    ): Result<SearchPage<MediaSearchResult>>

    suspend fun searchCharacters(
        query: String,
        page: Int
    ): Result<SearchPage<CharacterSearchResult>>

    suspend fun getTrending(
        mediaType: MediaType,
        includeAdult: Boolean
    ): Result<TrendingResult>
}
