package com.yumedev.seijakulistkmp.features.search.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.repository.SearchRepository
import com.yumedev.seijakulistkmp.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.firstOrNull

private suspend fun SettingsRepository.includeAdult(): Boolean =
    !(getSfwMode().firstOrNull() ?: true)

class SearchAllUseCase(
    private val repository: SearchRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(query: String, filters: SearchFilters): Result<UnifiedSearchResult> =
        repository.searchAll(
            query = query,
            filters = filters,
            perSection = SECTION_SIZE,
            includeAdult = settingsRepository.includeAdult()
        )

    companion object {
        const val SECTION_SIZE = 5
    }
}

class SearchMediaUseCase(
    private val repository: SearchRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(request: SearchRequest, page: Int): Result<SearchPage<MediaSearchResult>> =
        repository.searchMedia(request, page, settingsRepository.includeAdult())
}

class SearchCharactersUseCase(
    private val repository: SearchRepository
) {
    suspend operator fun invoke(query: String, page: Int): Result<SearchPage<CharacterSearchResult>> =
        repository.searchCharacters(query, page)
}

class GetTrendingUseCase(
    private val repository: SearchRepository,
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(mediaType: MediaType): Result<TrendingResult> =
        repository.getTrending(mediaType, settingsRepository.includeAdult())
}
