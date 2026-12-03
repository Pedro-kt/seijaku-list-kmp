package com.yumedev.seijakulistkmp.features.tracking.presentation.animelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStats
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetCardTypeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetCardTypeUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListStatsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetMediaListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFromListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RestoreListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ProgressUndoInfo
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.isProgressJump
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoInfo
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.validationMessageKey
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCardType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserAnimeListViewModel(
    private val getMediaListUseCase: GetMediaListUseCase,
    private val getListStatsUseCase: GetListStatsUseCase,
    private val updateListEntryUseCase: UpdateListEntryUseCase,
    private val removeFromListUseCase: RemoveFromListUseCase,
    private val getCardTypeUseCase: GetCardTypeUseCase,
    private val setCardTypeUseCase: SetCardTypeUseCase,
    private val restoreListEntryUseCase: RestoreListEntryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserAnimeListUiState())
    val uiState: StateFlow<UserAnimeListUiState> = _uiState.asStateFlow()

    private val updatingMediaIds = mutableSetOf<Int>()
    private var undoSnapshot: MediaListEntry? = null

    private var listObservationJob: Job? = null

    init {
        loadAnimeList()
        loadStats()
        loadCardType()
    }

    private fun loadCardType() {
        viewModelScope.launch {
            getCardTypeUseCase().collect { cardType ->
                _uiState.update { it.copy(cardType = cardType) }
            }
        }
    }

    fun onEvent(event: UserAnimeListEvent) {
        when (event) {
            is UserAnimeListEvent.FilterByStatus -> filterByStatus(event.status)
            is UserAnimeListEvent.SortBy -> sortBy(event.sortOption, event.ascending)
            is UserAnimeListEvent.Search -> search(event.query)
            UserAnimeListEvent.ToggleSearch -> toggleSearch()
            UserAnimeListEvent.HideSearch -> hideSearch()
            UserAnimeListEvent.ShowSortBottomSheet -> showSortBottomSheet()
            UserAnimeListEvent.HideSortBottomSheet -> hideSortBottomSheet()
            UserAnimeListEvent.ToggleCardType -> toggleCardType()
            is UserAnimeListEvent.RemoveEntry -> removeEntry(event.mediaId)
            is UserAnimeListEvent.IncrementProgress -> incrementProgress(event.mediaId)
            is UserAnimeListEvent.ChangeStatus -> changeStatus(event.mediaId, event.newStatus)
            is UserAnimeListEvent.EditEntry -> editEntry(event.entry)
            UserAnimeListEvent.HideEditBottomSheet -> hideEditBottomSheet()
            is UserAnimeListEvent.SaveEditedEntry -> saveEditedEntry(
                event.status,
                event.progress,
                event.progressVolumes,
                event.score,
                event.note,
                event.startDate,
                event.rewatches,
                event.priority
            )
            is UserAnimeListEvent.Refresh -> refresh()
            UserAnimeListEvent.ClearError -> clearError()
            UserAnimeListEvent.ClearSuccessMessage -> clearSuccessMessage()
            UserAnimeListEvent.UndoLastChange -> undoLastChange()
            UserAnimeListEvent.ClearUndo -> clearUndo()
        }
    }

    private fun loadAnimeList() {
        listObservationJob?.cancel()

        listObservationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getMediaListUseCase(MediaType.ANIME, _uiState.value.selectedStatus)
                .collect { entries ->
                    val sorted = sortEntries(
                        entries,
                        _uiState.value.sortBy,
                        _uiState.value.ascending
                    )
                    val filtered = filterEntries(sorted, _uiState.value.searchQuery)

                    _uiState.update {
                        it.copy(
                            entries = sorted,
                            filteredEntries = filtered,
                            isLoading = false,
                            isSearchVisible = if (sorted.isEmpty()) false else it.isSearchVisible,
                            searchQuery = if (sorted.isEmpty()) "" else it.searchQuery
                        )
                    }
                }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            getListStatsUseCase(MediaType.ANIME).collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    private fun filterByStatus(status: MediaListStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadAnimeList()
    }

    private fun sortBy(sortOption: MediaListSortOption, ascending: Boolean) {
        _uiState.update {
            it.copy(
                sortBy = sortOption,
                ascending = ascending,
                entries = sortEntries(it.entries, sortOption, ascending),
                filteredEntries = sortEntries(it.filteredEntries, sortOption, ascending),
                isSortBottomSheetVisible = false
            )
        }
    }

    private fun search(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                filteredEntries = filterEntries(it.entries, query)
            )
        }
    }

    private fun toggleSearch() {
        _uiState.update {
            it.copy(
                isSearchVisible = !it.isSearchVisible,
                searchQuery = if (!it.isSearchVisible) "" else it.searchQuery,
                filteredEntries = if (!it.isSearchVisible) it.entries else filterEntries(it.entries, it.searchQuery)
            )
        }
    }

    private fun hideSearch() {
        _uiState.update {
            it.copy(
                isSearchVisible = false,
                searchQuery = "",
                filteredEntries = it.entries
            )
        }
    }

    private fun showSortBottomSheet() {
        _uiState.update { it.copy(isSortBottomSheetVisible = true) }
    }

    private fun hideSortBottomSheet() {
        _uiState.update { it.copy(isSortBottomSheetVisible = false) }
    }

    private fun toggleCardType() {
        viewModelScope.launch {
            val newCardType = when (_uiState.value.cardType) {
                MediaListCardType.Compact -> MediaListCardType.Grid
                MediaListCardType.Grid -> MediaListCardType.Compact
            }
            setCardTypeUseCase(newCardType)
        }
    }

    private fun removeEntry(mediaId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            when (val result = removeFromListUseCase(mediaId, MediaType.ANIME)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "list_deleted_success"
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.exception.message ?: "Failed to remove entry"
                        )
                    }
                }
            }
        }
    }

    private fun refresh() {
        loadAnimeList()
        loadStats()
    }

    private fun incrementProgress(mediaId: Int) {
        viewModelScope.launch {
            synchronized(updatingMediaIds) {
                if (updatingMediaIds.contains(mediaId)) {
                    return@launch
                }
                updatingMediaIds.add(mediaId)
            }

            try {
                val entry = _uiState.value.entries.find { it.mediaId == mediaId }
                if (entry == null) {
                    synchronized(updatingMediaIds) {
                        updatingMediaIds.remove(mediaId)
                    }
                    return@launch
                }
                if (entry.status != MediaListStatus.CURRENT && entry.status != MediaListStatus.REPEATING) {
                    synchronized(updatingMediaIds) {
                        updatingMediaIds.remove(mediaId)
                    }
                    return@launch
                }

                val update = MediaListValidator.resolveIncrement(
                    currentStatus = entry.status,
                    currentProgress = entry.progress,
                    total = entry.mediaInfo?.totalEpisodes,
                    mediaStatus = entry.mediaInfo?.mediaStatus ?: entry.mediaStatus
                )

                if (update != null) {
                    when (val result = updateListEntryUseCase(
                        mediaId = mediaId,
                        mediaType = MediaType.ANIME,
                        progress = update.progress,
                        status = update.status
                    )) {
                        is Result.Success -> {
                        }
                        is Result.Failure -> {
                            _uiState.update {
                                it.copy(error = result.exception.message ?: "Failed to update progress")
                            }
                        }
                    }
                }
            } finally {
                synchronized(updatingMediaIds) {
                    updatingMediaIds.remove(mediaId)
                }
            }
        }
    }

    private fun changeStatus(mediaId: Int, newStatus: MediaListStatus) {
        viewModelScope.launch {
            when (val result = updateListEntryUseCase(
                mediaId = mediaId,
                mediaType = MediaType.ANIME,
                status = newStatus
            )) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(successMessage = "list_status_updated")
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(error = result.exception.message ?: "Failed to update status")
                    }
                }
            }
        }
    }

    private fun editEntry(entry: MediaListEntry) {
        _uiState.update {
            it.copy(
                isEditBottomSheetVisible = true,
                editingEntry = entry
            )
        }
    }

    private fun hideEditBottomSheet() {
        _uiState.update {
            it.copy(
                isEditBottomSheetVisible = false,
                editingEntry = null
            )
        }
    }

    private fun saveEditedEntry(
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) {
        viewModelScope.launch {
            val editingEntry = _uiState.value.editingEntry ?: return@launch

            val validation = MediaListValidator.validateStatusProgressConsistency(
                newStatus = status,
                newProgress = progress,
                total = editingEntry.mediaInfo?.totalEpisodes,
                mediaStatus = editingEntry.mediaInfo?.mediaStatus ?: editingEntry.mediaStatus
            )
            val hasProgressChange = progress != editingEntry.progress || status != editingEntry.status
            if (hasProgressChange && validation is MediaListValidator.ValidationResult.Invalid) {
                _uiState.update { it.copy(successMessage = validationMessageKey(validation.error)) }
                return@launch
            }

            when (val result = updateListEntryUseCase(
                mediaId = editingEntry.mediaId,
                mediaType = MediaType.ANIME,
                status = status,
                progress = progress,
                progressVolumes = progressVolumes,
                score = score ?: 0f,
                notes = note,
                startDate = startDate,
                repeatCount = rewatches,
                priority = priority
            )) {
                is Result.Success -> {
                    val isJump = isProgressJump(editingEntry, progress, progressVolumes)
                    if (isJump) undoSnapshot = editingEntry
                    _uiState.update {
                        it.copy(
                            isEditBottomSheetVisible = false,
                            editingEntry = null,
                            successMessage = if (isJump) null else "list_updated_success",
                            undoInfo = if (isJump) {
                                progressUndoInfo(editingEntry, progress, progressVolumes, status, editingEntry.mediaInfo?.title)
                            } else {
                                it.undoInfo
                            }
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            error = result.exception.message ?: "Failed to update entry"
                        )
                    }
                }
            }
        }
    }

    private fun undoLastChange() {
        val snapshot = undoSnapshot ?: return
        undoSnapshot = null
        _uiState.update { it.copy(undoInfo = null) }
        viewModelScope.launch {
            val result = restoreListEntryUseCase(snapshot)
            if (result is Result.Failure) {
                _uiState.update {
                    it.copy(successMessage = result.exception.message ?: "Failed to undo")
                }
            }
        }
    }

    private fun clearUndo() {
        undoSnapshot = null
        _uiState.update { it.copy(undoInfo = null) }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    private fun sortEntries(
        entries: List<MediaListEntry>,
        sortBy: MediaListSortOption,
        ascending: Boolean
    ): List<MediaListEntry> {
        val sorted = when (sortBy) {
            MediaListSortOption.TITLE -> entries.sortedBy { it.mediaInfo?.title?.lowercase() }
            MediaListSortOption.SCORE -> entries.sortedBy { it.score ?: 0f }
            MediaListSortOption.PROGRESS -> entries.sortedBy { it.progress }
            MediaListSortOption.UPDATED_AT -> entries.sortedBy { it.updatedAt }
        }
        return if (ascending) sorted else sorted.reversed()
    }

    private fun filterEntries(
        entries: List<MediaListEntry>,
        query: String
    ): List<MediaListEntry> {
        if (query.isBlank()) return entries

        return entries.filter { entry ->
            entry.mediaInfo?.title?.contains(query, ignoreCase = true) == true
        }
    }
}

data class UserAnimeListUiState(
    val entries: List<MediaListEntry> = emptyList(),
    val filteredEntries: List<MediaListEntry> = emptyList(),
    val selectedStatus: MediaListStatus? = null,
    val stats: MediaListStats? = null,
    val sortBy: MediaListSortOption = MediaListSortOption.TITLE,
    val ascending: Boolean = false,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val isSortBottomSheetVisible: Boolean = false,
    val isEditBottomSheetVisible: Boolean = false,
    val editingEntry: MediaListEntry? = null,
    val cardType: MediaListCardType = MediaListCardType.Compact,
    val isLoading: Boolean = true,
    val error: String? = null,
    val successMessage: String? = null,
    val undoInfo: ProgressUndoInfo? = null
)

sealed class UserAnimeListEvent {
    data class FilterByStatus(val status: MediaListStatus?) : UserAnimeListEvent()
    data class SortBy(val sortOption: MediaListSortOption, val ascending: Boolean) : UserAnimeListEvent()
    data class Search(val query: String) : UserAnimeListEvent()
    data object ToggleSearch : UserAnimeListEvent()
    data object HideSearch : UserAnimeListEvent()
    data object ShowSortBottomSheet : UserAnimeListEvent()
    data object HideSortBottomSheet : UserAnimeListEvent()
    data object ToggleCardType : UserAnimeListEvent()
    data class RemoveEntry(val mediaId: Int) : UserAnimeListEvent()
    data class IncrementProgress(val mediaId: Int) : UserAnimeListEvent()
    data class ChangeStatus(val mediaId: Int, val newStatus: MediaListStatus) : UserAnimeListEvent()
    data class EditEntry(val entry: MediaListEntry) : UserAnimeListEvent()
    data object HideEditBottomSheet : UserAnimeListEvent()
    data class SaveEditedEntry(
        val status: MediaListStatus,
        val progress: Int,
        val progressVolumes: Int?,
        val score: Float?,
        val note: String,
        val startDate: String?,
        val rewatches: Int,
        val priority: MediaListPriority
    ) : UserAnimeListEvent()
    data object Refresh : UserAnimeListEvent()
    data object ClearError : UserAnimeListEvent()
    data object ClearSuccessMessage : UserAnimeListEvent()
    data object UndoLastChange : UserAnimeListEvent()
    data object ClearUndo : UserAnimeListEvent()
}
