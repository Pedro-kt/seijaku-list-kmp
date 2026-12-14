package com.yumedev.seijakulistkmp.features.search

import androidx.lifecycle.SavedStateHandle
import com.yumedev.seijakulistkmp.features.schedule.FakeWatchingListRepository
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.usecase.GetTrendingUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ObserveListStatusesUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchAllUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchCharactersUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchMediaUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.SearchViewModel
import com.yumedev.seijakulistkmp.features.search.presentation.common.SearchResultsLoader
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeSearchRepository()
    private val recents = FakeRecentSearchRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(savedState: SavedStateHandle = SavedStateHandle()): SearchViewModel {
        val settings = FakeSettingsRepository()
        return SearchViewModel(
            savedStateHandle = savedState,
            resultsLoader = SearchResultsLoader(
                searchAll = SearchAllUseCase(repository, settings),
                searchMedia = SearchMediaUseCase(repository, settings),
                searchCharacters = SearchCharactersUseCase(repository),
                formatter = FakeFormatter()
            ),
            addToListController = FakeAddToListController(),
            getTrending = GetTrendingUseCase(repository, settings),
            observeListStatuses = ObserveListStatusesUseCase(FakeWatchingListRepository()),
            recentSearchRepository = recents,
            currentTimeMillis = { 1L }
        )
    }

    @Test
    fun searchStartsOnlyAfterPauseAndTwoCharacters() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onExpandedChange(true)

        viewModel.onQueryChange("f")
        advanceTimeBy(1_000)
        assertTrue(repository.allQueries.isEmpty())

        viewModel.onQueryChange("fri")
        advanceTimeBy(SearchViewModel.DEBOUNCE_MILLIS - 1)
        runCurrent()
        assertTrue(repository.allQueries.isEmpty())

        advanceTimeBy(2)
        runCurrent()
        assertEquals(listOf("fri"), repository.allQueries)
        assertTrue(recents.recentSearches.value.isEmpty())
    }

    @Test
    fun onlyLatestSearchIsShownWhenResponsesArriveOutOfOrder() = runTest(dispatcher) {
        repository.delayFor = { if (it == "naru") 5_000 else 10 }
        val viewModel = createViewModel()
        viewModel.onExpandedChange(true)

        viewModel.onQueryChange("naru")
        advanceTimeBy(SearchViewModel.DEBOUNCE_MILLIS + 1)
        viewModel.onQueryChange("naruto")
        advanceUntilIdle()

        val results = assertIs<ResultsUiState.Sections>(viewModel.results.value)
        assertEquals("naruto", results.anime.single().title)
    }

    @Test
    fun recentSearchKeepsItsQueryAndScope() = runTest(dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onRecentSearchClick(RecentSearch(1, "Gojo", SearchScope.CHARACTERS, 1))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state.isExpanded)
        assertEquals("Gojo", state.query)
        assertEquals(SearchScope.CHARACTERS, state.scope)
        assertEquals(SearchRequest.Text("Gojo", SearchScope.CHARACTERS), repository.requests.last())
        assertIs<ResultsUiState.Paged>(viewModel.results.value)
    }

    @Test
    fun retryRepeatsTheFailedSearchWithoutDuplicatingRecents() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onExpandedChange(true)
        repository.failNext = true

        viewModel.onQueryChange("frieren")
        viewModel.onSearchSubmit()
        advanceUntilIdle()
        assertIs<ResultsUiState.Error>(viewModel.results.value)

        viewModel.retry()
        advanceUntilIdle()

        assertIs<ResultsUiState.Sections>(viewModel.results.value)
        assertEquals(listOf("frieren", "frieren"), repository.allQueries)
        assertEquals(1, recents.recentSearches.value.size)
    }

    @Test
    fun changingScopeSearchesAgainWithoutTyping() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onExpandedChange(true)
        viewModel.onQueryChange("naruto")
        advanceUntilIdle()

        viewModel.onScopeChange(SearchScope.MANGA)
        runCurrent()
        advanceUntilIdle()

        assertEquals(SearchRequest.Text("naruto", SearchScope.MANGA), repository.requests.last())
        assertIs<ResultsUiState.Paged>(viewModel.results.value)
    }

    @Test
    fun collapsingClearsQueryAndResults() = runTest(dispatcher) {
        val viewModel = createViewModel()
        viewModel.onExpandedChange(true)
        viewModel.onQueryChange("frieren")
        advanceUntilIdle()

        viewModel.onExpandedChange(false)
        advanceUntilIdle()

        assertEquals("", viewModel.state.value.query)
        assertIs<ResultsUiState.Idle>(viewModel.results.value)
    }

    @Test
    fun restoredStateRunsTheSearchAgain() = runTest(dispatcher) {
        val savedState = SavedStateHandle(
            mapOf(
                "search_expanded" to true,
                "search_query" to "frieren",
                "search_scope" to SearchScope.MANGA.name
            )
        )

        val viewModel = createViewModel(savedState)
        advanceUntilIdle()

        assertEquals("frieren", viewModel.state.value.query)
        assertEquals(SearchRequest.Text("frieren", SearchScope.MANGA), repository.requests.last())
    }
}
