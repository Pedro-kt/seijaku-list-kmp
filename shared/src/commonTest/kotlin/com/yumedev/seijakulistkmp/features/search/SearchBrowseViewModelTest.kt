package com.yumedev.seijakulistkmp.features.search

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.FakeWatchingListRepository
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ObserveListStatusesUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchAllUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchCharactersUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchMediaUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.browse.SearchBrowseViewModel
import com.yumedev.seijakulistkmp.features.search.presentation.common.SearchResultsLoader
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SearchBrowseViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeSearchRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): SearchBrowseViewModel {
        val settings = FakeSettingsRepository()
        return SearchBrowseViewModel(
            resultsLoader = SearchResultsLoader(
                searchAll = SearchAllUseCase(repository, settings),
                searchMedia = SearchMediaUseCase(repository, settings),
                searchCharacters = SearchCharactersUseCase(repository),
                formatter = FakeFormatter()
            ),
            addToListController = FakeAddToListController(),
            observeListStatuses = ObserveListStatusesUseCase(FakeWatchingListRepository())
        )
    }

    @Test
    fun retryAfterMoodErrorRepeatsTheSameRequest() = runTest(dispatcher) {
        val request = SearchRequest.Genres(listOf("Drama", "Romance"), emptyList(), MediaType.ANIME)
        val viewModel = createViewModel()
        repository.failNext = true

        viewModel.start(request)
        advanceUntilIdle()
        assertIs<ResultsUiState.Error>(viewModel.results.value)

        viewModel.retry()
        advanceUntilIdle()

        assertIs<ResultsUiState.Paged>(viewModel.results.value)
        assertEquals(listOf<SearchRequest>(request, request), repository.requests)
    }

    @Test
    fun applyingFiltersReloadsWithTheFilters() = runTest(dispatcher) {
        val request = SearchRequest.Genres(listOf("Action"), emptyList(), MediaType.ANIME)
        val viewModel = createViewModel()
        viewModel.start(request)
        advanceUntilIdle()

        val filters = SearchFilters(format = "MOVIE")
        viewModel.onFiltersApply(filters)
        advanceUntilIdle()

        assertEquals(request.copy(filters = filters), repository.requests.last())
        assertEquals(1, viewModel.state.value.filters.activeCount)
    }
}
