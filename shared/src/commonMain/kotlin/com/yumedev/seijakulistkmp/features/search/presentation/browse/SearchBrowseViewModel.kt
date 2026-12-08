package com.yumedev.seijakulistkmp.features.search.presentation.browse

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.withFilters
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ListKey
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ObserveListStatusesUseCase
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListController
import com.yumedev.seijakulistkmp.features.search.presentation.common.SearchResultsLoader
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class SearchBrowseState(
    val filters: SearchFilters = SearchFilters(),
    val listStatuses: Map<ListKey, MediaListStatus> = emptyMap()
)

class SearchBrowseViewModel(
    private val resultsLoader: SearchResultsLoader,
    private val addToListController: AddToListController,
    private val observeListStatuses: ObserveListStatusesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SearchBrowseState())
    val state: StateFlow<SearchBrowseState> = _state.asStateFlow()

    val results = resultsLoader.state
    val addToList = addToListController.state

    private val triggers = MutableStateFlow<Trigger?>(null)
    private var triggerCounter = 0L

    init {
        viewModelScope.launch {
            observeListStatuses().collect { statuses ->
                _state.update { it.copy(listStatuses = statuses) }
            }
        }
        viewModelScope.launch {
            triggers.collectLatest { trigger ->
                if (trigger != null) resultsLoader.load(trigger.request)
            }
        }
    }

    fun start(request: SearchRequest) {
        if (triggers.value != null) return
        _state.update { it.copy(filters = request.filters) }
        emit(request)
    }

    fun onFiltersApply(filters: SearchFilters) {
        val current = triggers.value?.request ?: return
        if (filters == _state.value.filters) return
        _state.update { it.copy(filters = filters) }
        emit(current.withFilters(filters))
    }

    fun retry() {
        val current = triggers.value?.request ?: return
        emit(current)
    }

    fun loadMore() {
        resultsLoader.loadMore(viewModelScope)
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

    private fun emit(request: SearchRequest) {
        triggerCounter += 1
        triggers.value = Trigger(request, triggerCounter)
    }

    private data class Trigger(val request: SearchRequest, val id: Long)
}
