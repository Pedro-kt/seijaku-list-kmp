package com.yumedev.seijakulistkmp.features.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.error.ErrorMapper
import com.yumedev.seijakulistkmp.features.detail.domain.model.Episode
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.GetAnimeDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.GetMangaDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteEpisodesByMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ToggleFavoriteEpisodeUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.CheckAchievementsUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.toCore
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ValidationError
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.AddToListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.CheckInListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFromListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val getAnimeDetailUseCase: GetAnimeDetailUseCase,
    private val getMangaDetailUseCase: GetMangaDetailUseCase,
    private val addToListUseCase: AddToListUseCase,
    private val updateListEntryUseCase: UpdateListEntryUseCase,
    private val removeFromListUseCase: RemoveFromListUseCase,
    private val checkInListUseCase: CheckInListUseCase,
    private val getListEntryUseCase: GetListEntryUseCase,
    private val toggleFavoriteEpisodeUseCase: ToggleFavoriteEpisodeUseCase,
    private val observeFavoriteEpisodesByMediaUseCase: ObserveFavoriteEpisodesByMediaUseCase,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private val _events = Channel<DetailEvent>()
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    private var observeListEntryJob: Job? = null
    private var observeFavoriteEpisodesJob: Job? = null
    private var currentMediaId: Int? = null

    init {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { user ->
                val mediaId = currentMediaId
                if (mediaId != null) {
                    observeFavoriteEpisodes(mediaId)
                }
            }
        }
    }

    private suspend fun getUserId(): String {
        val firebaseUser = getCurrentUserUseCase().first()
        return if (firebaseUser != null) {
            firebaseUser.uid
        } else {
            val profile = getCurrentProfileUseCase().first()
            profile?.id?.toString() ?: "1"
        }
    }

    fun loadMediaDetail(id: Int, type: MediaType) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = when (type) {
                MediaType.ANIME -> getAnimeDetailUseCase(id)
                MediaType.MANGA -> getMangaDetailUseCase(id)
            }

            result.onSuccess { mediaDetail ->
                val isInList = checkInListUseCase(id, type.toCore())

                _state.update {
                    it.copy(
                        mediaDetail = mediaDetail.copy(isInList = isInList),
                        isLoading = false,
                        error = null
                    )
                }

                if (isInList) {
                    val entryResult = getListEntryUseCase(id, type.toCore())
                    entryResult.onSuccess { existingEntry ->
                        if (existingEntry != null && existingEntry.mediaStatus != mediaDetail.status) {
                            updateListEntryUseCase(
                                mediaId = id,
                                mediaType = type.toCore(),
                                mediaStatus = mediaDetail.status
                            )
                        }
                    }
                }

                observeListEntry(id, type)
                observeFavoriteEpisodes(id)
            }.onFailure { exception ->
                val errorType = ErrorMapper.mapToErrorType(exception)
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = errorType
                    )
                }
            }
        }
    }

    private fun observeListEntry(id: Int, type: MediaType) {
        observeListEntryJob?.cancel()
        observeListEntryJob = getListEntryUseCase.observe(id, type.toCore())
            .onEach { entry ->
                _state.update { currentState ->
                    currentState.copy(
                        listEntry = entry,
                        mediaDetail = currentState.mediaDetail?.copy(isInList = entry != null),
                        originalProgress = if (currentState.temporaryProgress == null) entry?.progress else currentState.originalProgress,
                        temporaryProgress = if (currentState.temporaryProgress == null) null else currentState.temporaryProgress
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeFavoriteEpisodes(mediaId: Int) {
        currentMediaId = mediaId
        observeFavoriteEpisodesJob?.cancel()
        viewModelScope.launch {
            val userId = getUserId()
            observeFavoriteEpisodesJob = observeFavoriteEpisodesByMediaUseCase(
                userId = userId,
                mediaId = mediaId
            ).onEach { favoriteEpisodes ->
                _state.update { currentState ->
                    val updatedMediaDetail = currentState.mediaDetail?.let { detail ->
                        val updatedEpisodes = detail.episodes_list?.map { episode ->
                            episode.copy(
                                isFavorite = favoriteEpisodes.any { it.episodeNumber == episode.number }
                            )
                        }
                        detail.copy(episodes_list = updatedEpisodes)
                    }
                    currentState.copy(mediaDetail = updatedMediaDetail)
                }
            }.launchIn(viewModelScope)
        }
    }

    fun retry(id: Int, type: MediaType) {
        loadMediaDetail(id, type)
    }

    fun toggleFavorite() {
        _state.update { currentState ->
            currentState.copy(
                mediaDetail = currentState.mediaDetail?.copy(
                    isFavorite = !currentState.mediaDetail.isFavorite
                )
            )
        }
    }

    fun toggleEpisodeFavorite(episodeNumber: Int, episodeTitle: String, thumbnailUrl: String?) {
        viewModelScope.launch {
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val userId = getUserId()

            toggleFavoriteEpisodeUseCase(
                userId = userId,
                mediaId = currentDetail.id,
                episodeNumber = episodeNumber,
                episodeTitle = episodeTitle,
                thumbnailUrl = thumbnailUrl
            )

            checkAchievementsUseCase(userId, AchievementTrigger.FavoriteEpisodeAdded(0))
        }
    }

    fun saveToList(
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
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val mediaType = currentDetail.type.toCore()

            val currentListEntry = _state.value.listEntry
            val isChangingStatus = currentListEntry != null && currentListEntry.status != status

            if (isChangingStatus && !MediaListValidator.isStatusAllowed(status, currentDetail.status)) {
                _events.send(DetailEvent.ShowError("detail_error_status_change|${currentDetail.status}"))
                return@launch
            }

            val total = when (mediaType) {
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> currentDetail.episodes
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> currentDetail.chapters
            }

            val validation = MediaListValidator.validateStatusProgressConsistency(
                newStatus = status,
                newProgress = progress,
                total = total,
                mediaStatus = currentDetail.status
            )
            if (validation is MediaListValidator.ValidationResult.Invalid) {
                val errorMessage = when (val error = validation.error) {
                    is ValidationError.ProgressNotZeroForPlanning -> "detail_validation_progress_zero_planning"
                    is ValidationError.ProgressNotCompleteForCompleted -> "detail_validation_progress_complete"
                    is ValidationError.ProgressNegative -> "detail_validation_progress_negative"
                    is ValidationError.ProgressExceedsMaxAllowed -> "detail_validation_progress_exceeds_max|${error.maxAllowed}"
                    is ValidationError.ProgressExceedsTotal -> "detail_validation_progress_exceeds_total"
                }
                _events.send(DetailEvent.ShowError(errorMessage))
                return@launch
            }

            if (!MediaListValidator.isScoreValid(score)) {
                _events.send(DetailEvent.ShowError("detail_error_invalid_score"))
                return@launch
            }

            if (!MediaListValidator.isNoteLengthValid(note)) {
                _events.send(DetailEvent.ShowError("detail_error_note_too_long"))
                return@launch
            }

            val mediaInfo = CachedMediaInfo(
                title = currentDetail.title,
                coverImage = currentDetail.coverImageUrl ?: currentDetail.bannerImageUrl,
                totalEpisodes = currentDetail.episodes,
                totalChapters = currentDetail.chapters,
                totalVolumes = currentDetail.volumes,
                mediaStatus = currentDetail.status,
                format = currentDetail.format,
                startYear = currentDetail.year,
                genres = currentDetail.genres,
                studios = currentDetail.studios
            )

            val result = if (currentDetail.isInList) {
                updateListEntryUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType,
                    status = status,
                    progress = progress,
                    progressVolumes = progressVolumes,
                    score = score,
                    notes = note.takeIf { it.isNotBlank() },
                    startDate = startDate,
                    repeatCount = rewatches,
                    priority = priority
                )
            } else {
                addToListUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType,
                    status = status,
                    mediaInfo = mediaInfo
                ).also {
                    if (it is Result.Success) {
                        updateListEntryUseCase(
                            mediaId = currentDetail.id,
                            mediaType = mediaType,
                            progress = progress,
                            progressVolumes = progressVolumes,
                            score = score,
                            notes = note.takeIf { it.isNotBlank() },
                            startDate = startDate,
                            repeatCount = rewatches,
                            priority = priority
                        )
                    }
                }
            }

            when (result) {
                is Result.Success -> {
                    _state.update { currentState ->
                        currentState.copy(
                            mediaDetail = currentState.mediaDetail?.copy(
                                isInList = true
                            )
                        )
                    }
                }
                is Result.Failure -> {
                    _events.send(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
    }

    fun incrementProgress() {
        val currentEntry = _state.value.listEntry ?: return
        val currentDetail = _state.value.mediaDetail ?: return
        val mediaType = currentDetail.type.toCore()

        val total = when (mediaType) {
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> currentDetail.episodes
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> currentDetail.chapters
        }

        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress

        if (!MediaListValidator.canIncrementProgress(
            currentStatus = currentEntry.status,
            currentProgress = currentProgress,
            total = total,
            mediaStatus = currentDetail.status
        )) {
            return
        }

        _state.update { currentState ->
            currentState.copy(
                temporaryProgress = currentProgress + 1,
                originalProgress = currentState.originalProgress ?: currentEntry.progress
            )
        }
    }

    fun decrementProgress() {
        val currentEntry = _state.value.listEntry ?: return
        val originalProgress = _state.value.originalProgress ?: currentEntry.progress
        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress

        if (currentProgress > originalProgress) {
            _state.update { it.copy(temporaryProgress = currentProgress - 1) }
        }
    }

    fun confirmProgress() {
        viewModelScope.launch {
            val temporaryProgress = _state.value.temporaryProgress ?: return@launch
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val currentEntry = _state.value.listEntry ?: return@launch
            val mediaType = currentDetail.type.toCore()

            val total = when (mediaType) {
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> currentDetail.episodes
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> currentDetail.chapters
            }

            val newStatus = if (total != null && temporaryProgress == total && currentDetail.status?.uppercase() == "FINISHED") {
                MediaListValidator.getAutoStatusOnCompletion(currentEntry.status, currentDetail.status)
            } else {
                currentEntry.status
            }

            updateListEntryUseCase(
                mediaId = currentDetail.id,
                mediaType = mediaType,
                progress = temporaryProgress,
                status = newStatus
            )

            _state.update { it.copy(temporaryProgress = null, originalProgress = null) }
        }
    }

    fun resetProgress() {
        _state.update { it.copy(temporaryProgress = null, originalProgress = null) }
    }

    fun showDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = true) }
    }

    fun dismissDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = false) }
    }

    fun deleteFromList() {
        viewModelScope.launch {
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val mediaType = currentDetail.type.toCore()

            dismissDeleteDialog()

            val result = removeFromListUseCase(
                mediaId = currentDetail.id,
                mediaType = mediaType
            )

            when (result) {
                is Result.Success -> {
                    _events.send(DetailEvent.NavigateBack)
                }
                is Result.Failure -> {
                    _events.send(DetailEvent.ShowError("detail_error_delete_failed|${result.exception.message}"))
                }
            }
        }
    }
}
