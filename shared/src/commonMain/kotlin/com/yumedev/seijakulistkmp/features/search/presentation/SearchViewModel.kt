package com.yumedev.seijakulistkmp.features.search.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.error.ErrorMapper
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.repository.RecentSearchRepository
import com.yumedev.seijakulistkmp.features.search.domain.usecase.GetTrendingUseCase
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ObserveListStatusesUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListController
import com.yumedev.seijakulistkmp.features.search.presentation.common.SearchResultsLoader
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import com.yumedev.seijakulistkmp.features.search.presentation.model.TrendingUiState
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val resultsLoader: SearchResultsLoader,
    private val addToListController: AddToListController,
    private val getTrending: GetTrendingUseCase,
    private val observeListStatuses: ObserveListStatusesUseCase,
    private val recentSearchRepository: RecentSearchRepository,
    private val currentTimeMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : ViewModel() {

    private val _state = MutableStateFlow(
        SearchState(
            isExpanded = savedStateHandle[KEY_EXPANDED] ?: false,
            query = savedStateHandle[KEY_QUERY] ?: "",
            scope = savedStateHandle.get<String>(KEY_SCOPE)?.let { name ->
                SearchScope.entries.firstOrNull { it.name == name }
            } ?: SearchScope.ALL,
            browseMediaType = savedStateHandle.get<String>(KEY_BROWSE_TYPE)?.let { name ->
                MediaType.entries.firstOrNull { it.name == name }
            } ?: MediaType.ANIME
        )
    )
    val state: StateFlow<SearchState> = _state.asStateFlow()

    val results = resultsLoader.state
    val addToList = addToListController.state

    private val triggers = MutableStateFlow<SearchTrigger?>(null)
    private var debounceJob: Job? = null
    private var trendingJob: Job? = null
    private var triggerCounter = 0L

    init {
        viewModelScope.launch {
            recentSearchRepository.recentSearches.collect { searches ->
                _state.update { it.copy(recentSearches = searches) }
            }
        }
        viewModelScope.launch {
            observeListStatuses().collect { statuses ->
                _state.update { it.copy(listStatuses = statuses) }
            }
        }
        viewModelScope.launch {
            triggers.collectLatest { trigger ->
                if (trigger == null) {
                    resultsLoader.clear()
                } else {
                    resultsLoader.load(trigger.request)
                }
            }
        }
        loadTrending()
        val restored = _state.value
        if (restored.isExpanded && restored.query.isSearchable()) {
            triggerSearch(restored.query.trim())
        }
    }

    fun onExpandedChange(expanded: Boolean) {
        if (expanded == _state.value.isExpanded) return
        if (expanded) {
            updateState { it.copy(isExpanded = true) }
        } else {
            debounceJob?.cancel()
            triggers.value = null
            updateState { it.copy(isExpanded = false, query = "") }
        }
    }

    fun onQueryChange(query: String) {
        if (query == _state.value.query) return
        updateState { it.copy(query = query) }
        debounceJob?.cancel()
        val trimmed = query.trim()
        if (!trimmed.isSearchable()) {
            triggers.value = null
            return
        }
        debounceJob = viewModelScope.launch {
            delay(DEBOUNCE_MILLIS)
            triggerSearch(trimmed)
        }
    }

    fun onSearchSubmit() {
        val trimmed = _state.value.query.trim()
        if (!trimmed.isSearchable()) return
        debounceJob?.cancel()
        saveRecent(trimmed, _state.value.scope)
        val currentRequest = triggers.value?.request
        if (currentRequest != textRequest(trimmed) || results.value is ResultsUiState.Error) {
            triggerSearch(trimmed)
        }
    }

    fun onScopeChange(scope: SearchScope) {
        if (scope == _state.value.scope) return
        updateState { it.copy(scope = scope) }
        rerunIfSearchable()
    }

    fun onFiltersApply(filters: SearchFilters) {
        if (filters == _state.value.filters) return
        updateState { it.copy(filters = filters) }
        rerunIfSearchable()
    }

    fun onRecentSearchClick(recent: RecentSearch) {
        debounceJob?.cancel()
        updateState { it.copy(isExpanded = true, query = recent.query, scope = recent.scope) }
        saveRecent(recent.query, recent.scope)
        triggerSearch(recent.query)
    }

    fun onRemoveRecentSearch(recent: RecentSearch) {
        recentSearchRepository.removeRecentSearch(recent.id)
    }

    fun onClearRecentSearches() {
        recentSearchRepository.clearAllRecentSearches()
    }

    fun onResultOpened() {
        val trimmed = _state.value.query.trim()
        if (_state.value.isExpanded && trimmed.isSearchable()) {
            saveRecent(trimmed, _state.value.scope)
        }
    }

    fun retry() {
        val current = triggers.value ?: return
        triggerCounter += 1
        triggers.value = current.copy(id = triggerCounter)
    }

    fun loadMore() {
        resultsLoader.loadMore(viewModelScope)
    }

    fun onBrowseMediaTypeChange(mediaType: MediaType) {
        if (mediaType == _state.value.browseMediaType) return
        updateState { it.copy(browseMediaType = mediaType) }
        loadTrending()
    }

    fun retryTrending() {
        loadTrending()
    }

    fun onAddToListClick(item: MediaResultUi) {
        addToListController.open(viewModelScope, item)
    }

    fun onAddToListDismiss() {
        addToListController.dismiss()
    }

    fun onAddToListEventConsumed() {
        addToListController.consumeEvent()
    }

    fun onAddToListSave(
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) {
        addToListController.save(
            viewModelScope, status, progress, progressVolumes, score, note, startDate, rewatches, priority
        )
    }

    private fun loadTrending() {
        trendingJob?.cancel()
        val mediaType = _state.value.browseMediaType
        trendingJob = viewModelScope.launch {
            _state.update { it.copy(trending = TrendingUiState.Loading) }
            val trending = when (val result = getTrending(mediaType)) {
                is Result.Success -> TrendingUiState.Content(result.data.items, result.data.fromCache)
                is Result.Failure -> TrendingUiState.Error(ErrorMapper.mapToErrorType(result.exception))
            }
            _state.update { it.copy(trending = trending) }
        }
    }

    private fun rerunIfSearchable() {
        val trimmed = _state.value.query.trim()
        if (_state.value.isExpanded && trimmed.isSearchable()) {
            debounceJob?.cancel()
            triggerSearch(trimmed)
        }
    }

    private fun triggerSearch(query: String) {
        triggerCounter += 1
        triggers.value = SearchTrigger(textRequest(query), triggerCounter)
    }

    private fun textRequest(query: String): SearchRequest.Text {
        val current = _state.value
        return SearchRequest.Text(query = query, scope = current.scope, filters = current.filters)
    }

    private fun saveRecent(query: String, scope: SearchScope) {
        recentSearchRepository.addRecentSearch(query, scope, currentTimeMillis())
    }

    private inline fun updateState(transform: (SearchState) -> SearchState) {
        _state.update(transform)
        val current = _state.value
        savedStateHandle[KEY_EXPANDED] = current.isExpanded
        savedStateHandle[KEY_QUERY] = current.query
        savedStateHandle[KEY_SCOPE] = current.scope.name
        savedStateHandle[KEY_BROWSE_TYPE] = current.browseMediaType.name
    }

    private fun String.isSearchable(): Boolean = trim().length >= MIN_QUERY_LENGTH

    private data class SearchTrigger(val request: SearchRequest, val id: Long)

    companion object {
        const val MIN_QUERY_LENGTH = 2
        const val DEBOUNCE_MILLIS = 300L
        private const val KEY_EXPANDED = "search_expanded"
        private const val KEY_QUERY = "search_query"
        private const val KEY_SCOPE = "search_scope"
        private const val KEY_BROWSE_TYPE = "search_browse_type"
    }
}
