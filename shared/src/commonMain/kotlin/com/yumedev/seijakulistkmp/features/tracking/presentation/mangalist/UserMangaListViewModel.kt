package com.yumedev.seijakulistkmp.features.tracking.presentation.mangalist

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
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictResolution
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ExportToMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListStatsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetMediaListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ImportFromMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFromListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveAllImportConflictsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveImportConflictUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCardType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserMangaListViewModel(
    private val getMediaListUseCase: GetMediaListUseCase,
    private val getListStatsUseCase: GetListStatsUseCase,
    private val updateListEntryUseCase: UpdateListEntryUseCase,
    private val removeFromListUseCase: RemoveFromListUseCase,
    private val exportToMALUseCase: ExportToMALUseCase,
    private val importFromMALUseCase: ImportFromMALUseCase,
    private val resolveImportConflictUseCase: ResolveImportConflictUseCase,
    private val resolveAllImportConflictsUseCase: ResolveAllImportConflictsUseCase,
    private val getCardTypeUseCase: GetCardTypeUseCase,
    private val setCardTypeUseCase: SetCardTypeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserMangaListUiState())
    val uiState: StateFlow<UserMangaListUiState> = _uiState.asStateFlow()

    private val updatingMediaIds = mutableSetOf<Int>()

    private var listObservationJob: Job? = null

    init {
        loadMangaList()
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

    fun onEvent(event: UserMangaListEvent) {
        when (event) {
            is UserMangaListEvent.FilterByStatus -> filterByStatus(event.status)
            is UserMangaListEvent.SortBy -> sortBy(event.sortOption, event.ascending)
            is UserMangaListEvent.Search -> search(event.query)
            UserMangaListEvent.ToggleSearch -> toggleSearch()
            UserMangaListEvent.HideSearch -> hideSearch()
            UserMangaListEvent.ShowSortBottomSheet -> showSortBottomSheet()
            UserMangaListEvent.HideSortBottomSheet -> hideSortBottomSheet()
            UserMangaListEvent.ToggleCardType -> toggleCardType()
            is UserMangaListEvent.RemoveEntry -> removeEntry(event.mediaId)
            is UserMangaListEvent.IncrementProgress -> incrementProgress(event.mediaId)
            is UserMangaListEvent.ChangeStatus -> changeStatus(event.mediaId, event.newStatus)
            is UserMangaListEvent.EditEntry -> editEntry(event.entry)
            UserMangaListEvent.HideEditBottomSheet -> hideEditBottomSheet()
            is UserMangaListEvent.SaveEditedEntry -> saveEditedEntry(
                event.status,
                event.progress,
                event.progressVolumes,
                event.score,
                event.note,
                event.startDate,
                event.rewatches,
                event.priority
            )
            is UserMangaListEvent.ExportToMAL -> exportToMAL()
            is UserMangaListEvent.ImportFromMAL -> importFromMAL(event.xmlContent)
            UserMangaListEvent.DismissImportResultDialog -> dismissImportResultDialog()
            UserMangaListEvent.ShowConflictResolutionDialog -> showConflictResolutionDialog()
            UserMangaListEvent.DismissConflictDialog -> dismissConflictDialog()
            is UserMangaListEvent.ResolveConflict -> resolveConflict(event.conflict, event.resolution)
            is UserMangaListEvent.ResolveAllConflicts -> resolveAllConflicts(event.resolution)
            is UserMangaListEvent.Refresh -> refresh()
            UserMangaListEvent.ClearError -> clearError()
            UserMangaListEvent.ClearSuccessMessage -> clearSuccessMessage()
            UserMangaListEvent.DismissExportDialog -> dismissExportDialog()
        }
    }

    private fun loadMangaList() {
        listObservationJob?.cancel()

        listObservationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getMediaListUseCase(MediaType.MANGA, _uiState.value.selectedStatus)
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
            getListStatsUseCase(MediaType.MANGA).collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    private fun filterByStatus(status: MediaListStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadMangaList()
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

            when (val result = removeFromListUseCase(mediaId, MediaType.MANGA)) {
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

    private fun exportToMAL() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, error = null) }

            when (val result = exportToMALUseCase(MediaType.MANGA)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            exportSuccess = true,
                            exportedXml = result.data
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            error = result.exception.message ?: "Failed to export to MAL"
                        )
                    }
                }
            }
        }
    }

    private fun refresh() {
        loadMangaList()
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

                val maxProgress = entry.mediaInfo?.totalChapters

                if (maxProgress == null || entry.progress < maxProgress) {
                    val newProgress = entry.progress + 1

                    val shouldComplete = maxProgress != null && newProgress >= maxProgress
                    val newStatus = if (shouldComplete) MediaListStatus.COMPLETED else null

                    when (val result = updateListEntryUseCase(
                        mediaId = mediaId,
                        mediaType = MediaType.MANGA,
                        progress = newProgress,
                        status = newStatus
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
                mediaType = MediaType.MANGA,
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

            when (val result = updateListEntryUseCase(
                mediaId = editingEntry.mediaId,
                mediaType = MediaType.MANGA,
                status = status,
                progress = progress,
                progressVolumes = progressVolumes,
                score = score,
                notes = note.ifBlank { null },
                startDate = startDate,
                repeatCount = rewatches,
                priority = priority
            )) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isEditBottomSheetVisible = false,
                            editingEntry = null,
                            successMessage = "list_updated_success"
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

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    private fun dismissExportDialog() {
        _uiState.update {
            it.copy(
                exportSuccess = false,
                exportedXml = null
            )
        }
    }

    private fun importFromMAL(xmlContent: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, error = null) }

            when (val result = importFromMALUseCase(xmlContent, MediaType.MANGA)) {
                is Result.Success -> {
                    val importResult = result.data
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            importResult = importResult,
                            showImportResultDialog = true,
                            currentConflicts = importResult.conflicts
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            error = result.exception.message ?: "Failed to import XML"
                        )
                    }
                }
            }
        }
    }

    private fun dismissImportResultDialog() {
        _uiState.update {
            it.copy(
                showImportResultDialog = false,
                importResult = null
            )
        }
    }

    private fun showConflictResolutionDialog() {
        _uiState.update {
            it.copy(
                showImportResultDialog = false,
                showConflictDialog = true
            )
        }
    }

    private fun dismissConflictDialog() {
        _uiState.update {
            it.copy(
                showConflictDialog = false,
                currentConflicts = emptyList()
            )
        }
    }

    private fun resolveConflict(conflict: ImportConflict, resolution: ConflictResolution) {
        viewModelScope.launch {
            when (val result = resolveImportConflictUseCase(conflict, resolution)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            currentConflicts = it.currentConflicts.filter { c -> c != conflict },
                            successMessage = "Conflict resolved"
                        )
                    }

                    if (_uiState.value.currentConflicts.isEmpty()) {
                        dismissConflictDialog()
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(error = result.exception.message ?: "Failed to resolve conflict")
                    }
                }
            }
        }
    }

    private fun resolveAllConflicts(resolution: ConflictResolution) {
        viewModelScope.launch {
            when (val result = resolveAllImportConflictsUseCase(_uiState.value.currentConflicts, resolution)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            currentConflicts = emptyList(),
                            showConflictDialog = false,
                            successMessage = "${result.data.size} conflicts resolved"
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(error = result.exception.message ?: "Failed to resolve conflicts")
                    }
                }
            }
        }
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

data class UserMangaListUiState(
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
    val isExporting: Boolean = false,
    val exportSuccess: Boolean = false,
    val exportedXml: String? = null,
    val isImporting: Boolean = false,
    val importResult: ImportResult? = null,
    val showImportResultDialog: Boolean = false,
    val showConflictDialog: Boolean = false,
    val currentConflicts: List<ImportConflict> = emptyList(),
    val error: String? = null,
    val successMessage: String? = null
)

sealed class UserMangaListEvent {
    data class FilterByStatus(val status: MediaListStatus?) : UserMangaListEvent()
    data class SortBy(val sortOption: MediaListSortOption, val ascending: Boolean) : UserMangaListEvent()
    data class Search(val query: String) : UserMangaListEvent()
    data object ToggleSearch : UserMangaListEvent()
    data object HideSearch : UserMangaListEvent()
    data object ShowSortBottomSheet : UserMangaListEvent()
    data object HideSortBottomSheet : UserMangaListEvent()
    data object ToggleCardType : UserMangaListEvent()
    data class RemoveEntry(val mediaId: Int) : UserMangaListEvent()
    data class IncrementProgress(val mediaId: Int) : UserMangaListEvent()
    data class ChangeStatus(val mediaId: Int, val newStatus: MediaListStatus) : UserMangaListEvent()
    data class EditEntry(val entry: MediaListEntry) : UserMangaListEvent()
    data object HideEditBottomSheet : UserMangaListEvent()
    data class SaveEditedEntry(
        val status: MediaListStatus,
        val progress: Int,
        val progressVolumes: Int?,
        val score: Float?,
        val note: String,
        val startDate: String?,
        val rewatches: Int,
        val priority: MediaListPriority
    ) : UserMangaListEvent()
    data object ExportToMAL : UserMangaListEvent()
    data class ImportFromMAL(val xmlContent: String) : UserMangaListEvent()
    data object DismissImportResultDialog : UserMangaListEvent()
    data object ShowConflictResolutionDialog : UserMangaListEvent()
    data object DismissConflictDialog : UserMangaListEvent()
    data class ResolveConflict(val conflict: ImportConflict, val resolution: ConflictResolution) : UserMangaListEvent()
    data class ResolveAllConflicts(val resolution: ConflictResolution) : UserMangaListEvent()
    data object Refresh : UserMangaListEvent()
    data object ClearError : UserMangaListEvent()
    data object ClearSuccessMessage : UserMangaListEvent()
    data object DismissExportDialog : UserMangaListEvent()
}
