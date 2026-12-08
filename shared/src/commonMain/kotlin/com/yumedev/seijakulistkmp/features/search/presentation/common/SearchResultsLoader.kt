package com.yumedev.seijakulistkmp.features.search.presentation.common

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.error.ErrorMapper
import com.yumedev.seijakulistkmp.core.util.MediaStringFormatter
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchAllUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchCharactersUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.SearchMediaUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchResultsLoader(
    private val searchAll: SearchAllUseCase,
    private val searchMedia: SearchMediaUseCase,
    private val searchCharacters: SearchCharactersUseCase,
    private val formatter: MediaStringFormatter
) {
    private val _state = MutableStateFlow<ResultsUiState>(ResultsUiState.Idle)
    val state: StateFlow<ResultsUiState> = _state.asStateFlow()

    var currentRequest: SearchRequest? = null
        private set

    private var loadMoreJob: Job? = null

    fun clear() {
        loadMoreJob?.cancel()
        currentRequest = null
        _state.value = ResultsUiState.Idle
    }

    suspend fun load(request: SearchRequest) {
        loadMoreJob?.cancel()
        currentRequest = request
        _state.value = ResultsUiState.Loading
        val newState = if (request is SearchRequest.Text && request.scope == SearchScope.ALL) {
            loadSections(request)
        } else {
            loadPage(request, page = 1, previous = null)
        }
        if (currentRequest == request) {
            _state.value = newState
        }
    }

    fun loadMore(scope: CoroutineScope) {
        val request = currentRequest ?: return
        val current = _state.value as? ResultsUiState.Paged ?: return
        if (!current.hasNextPage || current.isLoadingMore || loadMoreJob?.isActive == true) return
        _state.value = current.copy(isLoadingMore = true, loadMoreError = null)
        loadMoreJob = scope.launch {
            val newState = loadPage(request, current.nextPage, current)
            if (currentRequest == request) {
                _state.value = newState
            }
        }
    }

    private suspend fun loadSections(request: SearchRequest.Text): ResultsUiState =
        when (val result = searchAll(request.query, request.filters)) {
            is Result.Success -> {
                val data = result.data
                if (data.isEmpty) {
                    ResultsUiState.Empty
                } else {
                    ResultsUiState.Sections(
                        anime = data.anime.map { it.toUi(formatter) },
                        manga = data.manga.map { it.toUi(formatter) },
                        characters = data.characters.map { it.toUi() },
                        hasMoreAnime = data.hasMoreAnime,
                        hasMoreManga = data.hasMoreManga,
                        hasMoreCharacters = data.hasMoreCharacters,
                        fromCache = data.fromCache
                    )
                }
            }
            is Result.Failure -> ResultsUiState.Error(ErrorMapper.mapToErrorType(result.exception))
        }

    private suspend fun loadPage(
        request: SearchRequest,
        page: Int,
        previous: ResultsUiState.Paged?
    ): ResultsUiState {
        val isCharacters = request is SearchRequest.Text && request.scope == SearchScope.CHARACTERS
        val newState: Result<ResultsUiState.Paged> = if (isCharacters) {
            searchCharacters((request as SearchRequest.Text).query, page).map { result ->
                val base = previous ?: ResultsUiState.Paged()
                base.copy(
                    characters = PagedMerge.merge(
                        base.characters,
                        result.items.map { it.toUi() },
                        key = { it.id }
                    ),
                    nextPage = page + 1,
                    hasNextPage = result.hasNextPage,
                    isLoadingMore = false,
                    loadMoreError = null,
                    fromCache = result.fromCache
                )
            }
        } else {
            when (val result = searchMedia(request, page)) {
                is Result.Success -> {
                    val pageData = result.data
                    val uiItems = pageData.items.map { it.toUi(formatter) }
                    val base = previous ?: ResultsUiState.Paged()
                    Result.Success(
                        base.copy(
                            media = PagedMerge.merge(base.media, uiItems, key = { it.id }),
                            nextPage = page + 1,
                            hasNextPage = pageData.hasNextPage,
                            isLoadingMore = false,
                            loadMoreError = null,
                            fromCache = pageData.fromCache
                        )
                    )
                }
                is Result.Failure -> result
            }
        }
        return when (newState) {
            is Result.Success -> if (newState.data.itemCount == 0) ResultsUiState.Empty else newState.data
            is Result.Failure -> {
                val errorType = ErrorMapper.mapToErrorType(newState.exception)
                previous?.copy(isLoadingMore = false, loadMoreError = errorType)
                    ?: ResultsUiState.Error(errorType)
            }
        }
    }
}
