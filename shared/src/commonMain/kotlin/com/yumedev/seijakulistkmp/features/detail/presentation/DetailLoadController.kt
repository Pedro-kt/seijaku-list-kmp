package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailLoadState(
    val detail: MediaDetail? = null,
    val isLoading: Boolean = false,
    val isStale: Boolean = false,
    val error: Throwable? = null
)

class DetailLoadController(
    private val scope: CoroutineScope,
    private val observeDetail: (Int, MediaType) -> Flow<DetailLoad>,
    private val isOnline: Flow<Boolean>
) {
    private val _state = MutableStateFlow(DetailLoadState())
    val state: StateFlow<DetailLoadState> = _state.asStateFlow()

    private val _freshDetails = MutableSharedFlow<MediaDetail>(extraBufferCapacity = 1)
    val freshDetails: SharedFlow<MediaDetail> = _freshDetails.asSharedFlow()

    private var key: Pair<Int, MediaType>? = null
    private var loadJob: Job? = null
    private var connectivityJob: Job? = null

    fun load(id: Int, type: MediaType) {
        val newKey = id to type
        if (key == newKey) return
        key = newKey
        _state.value = DetailLoadState()
        start(newKey)
        watchConnectivity()
    }

    fun retry() {
        val current = key ?: return
        if (loadJob?.isActive == true) return
        start(current)
    }

    private fun start(target: Pair<Int, MediaType>) {
        loadJob?.cancel()
        loadJob = scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            observeDetail(target.first, target.second).collect { load ->
                when (load) {
                    is DetailLoad.Cached -> _state.update { it.copy(detail = load.detail) }
                    is DetailLoad.Fresh -> {
                        _state.update {
                            it.copy(detail = load.detail, isLoading = false, isStale = false, error = null)
                        }
                        _freshDetails.tryEmit(load.detail)
                    }
                    is DetailLoad.Failed -> _state.update {
                        if (it.detail != null) {
                            it.copy(isLoading = false, isStale = true, error = null)
                        } else {
                            it.copy(isLoading = false, isStale = false, error = load.error)
                        }
                    }
                }
            }
        }
    }

    private fun watchConnectivity() {
        connectivityJob?.cancel()
        connectivityJob = scope.launch {
            var wasOnline: Boolean? = null
            isOnline.distinctUntilChanged().collect { online ->
                val reconnected = wasOnline == false && online
                wasOnline = online
                val current = _state.value
                if (reconnected && (current.isStale || current.error != null)) retry()
            }
        }
    }
}
