package com.yumedev.seijakulistkmp.features.search.presentation.common

import androidx.compose.runtime.Immutable
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.AddToListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AddToListEvent {
    SAVED,
    FAILED
}

@Immutable
data class AddToListUiState(
    val item: MediaResultUi? = null,
    val existingEntry: MediaListEntry? = null,
    val event: AddToListEvent? = null
)

interface AddToListController {
    val state: StateFlow<AddToListUiState>
    fun open(scope: CoroutineScope, item: MediaResultUi)
    fun dismiss()
    fun consumeEvent()
    fun save(
        scope: CoroutineScope,
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    )
}

class DefaultAddToListController(
    private val addToListUseCase: AddToListUseCase,
    private val updateListEntryUseCase: UpdateListEntryUseCase,
    private val getListEntryUseCase: GetListEntryUseCase
) : AddToListController {
    private val _state = MutableStateFlow(AddToListUiState())
    override val state: StateFlow<AddToListUiState> = _state.asStateFlow()

    override fun open(scope: CoroutineScope, item: MediaResultUi) {
        scope.launch {
            val entry = (getListEntryUseCase(item.id, item.mediaType) as? Result.Success)?.data
            _state.update { it.copy(item = item, existingEntry = entry) }
        }
    }

    override fun dismiss() {
        _state.update { it.copy(item = null, existingEntry = null) }
    }

    override fun consumeEvent() {
        _state.update { it.copy(event = null) }
    }

    override fun save(
        scope: CoroutineScope,
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) {
        val current = _state.value
        val item = current.item ?: return
        scope.launch {
            val result = if (current.existingEntry != null) {
                updateListEntryUseCase(
                    mediaId = item.id,
                    mediaType = item.mediaType,
                    status = status,
                    progress = progress,
                    progressVolumes = progressVolumes,
                    score = score ?: 0f,
                    notes = note,
                    startDate = startDate,
                    repeatCount = rewatches,
                    priority = priority
                )
            } else {
                addToListUseCase(
                    mediaId = item.id,
                    mediaType = item.mediaType,
                    status = status,
                    mediaInfo = CachedMediaInfo(
                        title = item.title,
                        coverImage = item.coverUrl,
                        totalEpisodes = item.episodes,
                        totalChapters = item.chapters,
                        totalVolumes = item.volumes,
                        mediaStatus = item.status,
                        format = null,
                        startYear = item.year,
                        genres = item.genres.takeIf { it.isNotEmpty() }
                    ),
                    progress = progress,
                    progressVolumes = progressVolumes,
                    score = score,
                    notes = note.takeIf { it.isNotBlank() },
                    startDate = startDate,
                    repeatCount = rewatches,
                    priority = priority,
                    idMal = item.idMal
                )
            }
            when (result) {
                is Result.Success -> _state.update {
                    AddToListUiState(event = AddToListEvent.SAVED)
                }
                is Result.Failure -> _state.update { it.copy(event = AddToListEvent.FAILED) }
            }
        }
    }
}
