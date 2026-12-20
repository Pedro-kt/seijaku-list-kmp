package com.yumedev.seijakulistkmp.features.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.common.ApplicationScope
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.error.ErrorMapper
import com.yumedev.seijakulistkmp.core.network.ConnectivityObserver
import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteEpisode
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.EpisodeFavorites
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteEpisodesByMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveMediaDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SetFavoriteMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ToggleFavoriteEpisodeUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.toCore
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressAction
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.AddToListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.CheckInListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFromListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RestoreListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressUpdate
import kotlinx.datetime.Clock
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.isProgressJump
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoInfo
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ProgressUndoInfo
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.validationMessageKey
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val observeMediaDetailUseCase: ObserveMediaDetailUseCase,
    private val observeFavoriteMediaUseCase: ObserveFavoriteMediaUseCase,
    private val setFavoriteMediaUseCase: SetFavoriteMediaUseCase,
    private val connectivityObserver: ConnectivityObserver,
    private val addToListUseCase: AddToListUseCase,
    private val updateListEntryUseCase: UpdateListEntryUseCase,
    private val removeFromListUseCase: RemoveFromListUseCase,
    private val checkInListUseCase: CheckInListUseCase,
    private val getListEntryUseCase: GetListEntryUseCase,
    private val toggleFavoriteEpisodeUseCase: ToggleFavoriteEpisodeUseCase,
    private val observeFavoriteEpisodesByMediaUseCase: ObserveFavoriteEpisodesByMediaUseCase,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val restoreListEntryUseCase: RestoreListEntryUseCase,
    private val applicationScope: ApplicationScope
) : ViewModel() {

    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private val _events = Channel<DetailEvent>(Channel.BUFFERED)
    val events: Flow<DetailEvent> = _events.receiveAsFlow()

    private val loadController = DetailLoadController(
        scope = viewModelScope,
        observeDetail = { id, type -> observeMediaDetailUseCase(id, type) },
        isOnline = connectivityObserver.isOnline
    )

    val nowSeconds: StateFlow<Long> = flow {
        while (true) {
            emit(Clock.System.now().epochSeconds)
            delay(CLOCK_TICK_MS)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Clock.System.now().epochSeconds)

    private val favoriteEpisodes = MutableStateFlow<List<FavoriteEpisode>>(emptyList())
    private val isTitleFavorite = MutableStateFlow(false)
    private val knownInList = MutableStateFlow(false)
    private var loadStarted = false

    private var observeListEntryJob: Job? = null
    private var observeFavoriteEpisodesJob: Job? = null
    private var observeTitleFavoriteJob: Job? = null
    private var currentMediaId: Int? = null
    private var progressConfirmJob: Job? = null
    private var latestReleasedRefreshJob: Job? = null
    private var undoSnapshot: MediaListEntry? = null
    private val entryWriteMutex = Mutex()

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
        if (loadStarted) return
        loadStarted = true

        observeListEntry(id, type)
        observeFavoriteEpisodes(id)
        observeTitleFavorite(id, type)

        viewModelScope.launch {
            knownInList.value = knownInList.value || checkInListUseCase(id, type.toCore())
            combine(
                loadController.state,
                favoriteEpisodes,
                isTitleFavorite,
                knownInList
            ) { load, favoriteEpisodes, titleFavorite, inList ->
                val detail = load.detail?.let { decorate(it, favoriteEpisodes, titleFavorite, inList) }
                load to detail
            }.collect { (load, detail) ->
                val previousDetail = _state.value.mediaDetail
                _state.update {
                    it.copy(
                        mediaDetail = detail,
                        isLoading = load.isLoading,
                        isStale = load.isStale,
                        error = load.error?.let { error -> ErrorMapper.mapToErrorType(error) }
                    )
                }
                val airingChanged = detail?.nextAiringEpisode != previousDetail?.nextAiringEpisode
                if (detail != null && (previousDetail == null || airingChanged)) {
                    refreshLatestReleased()
                }
            }
        }

        loadController.freshDetails
            .onEach { fresh -> syncCachedMediaStatus(fresh) }
            .launchIn(viewModelScope)

        loadController.load(id, type)
    }

    private fun decorate(
        detail: MediaDetail,
        favorites: List<FavoriteEpisode>,
        titleFavorite: Boolean,
        inList: Boolean
    ): MediaDetail {
        val episodes = detail.episodeList.mapIndexed { index, episode ->
            val key = EpisodeFavorites.key(episode.number, index)
            episode.copy(isFavorite = EpisodeFavorites.find(favorites, key, episode.title) != null)
        }
        return detail.copy(
            episodeList = episodes,
            isFavorite = titleFavorite,
            isInList = inList || detail.isInList
        )
    }

    private suspend fun syncCachedMediaStatus(fresh: MediaDetail) {
        val mediaType = fresh.type.toCore()
        val existingEntry = getListEntryUseCase(fresh.id, mediaType).getOrNull() ?: return
        if (existingEntry.mediaStatus == fresh.status) return
        entryWriteMutex.withLock {
            updateListEntryUseCase(
                mediaId = fresh.id,
                mediaType = mediaType,
                mediaStatus = fresh.status
            )
        }
    }

    private fun observeTitleFavorite(id: Int, type: MediaType) {
        observeTitleFavoriteJob?.cancel()
        observeTitleFavoriteJob = observeFavoriteMediaUseCase(id, type)
            .onEach { isTitleFavorite.value = it }
            .launchIn(viewModelScope)
    }

    private fun observeListEntry(id: Int, type: MediaType) {
        observeListEntryJob?.cancel()
        observeListEntryJob = getListEntryUseCase.observe(id, type.toCore())
            .onEach { entry ->
                knownInList.value = entry != null
                _state.update { currentState ->
                    currentState.copy(
                        listEntry = entry,
                        mediaDetail = currentState.mediaDetail?.copy(isInList = entry != null)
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
            ).onEach { favorites ->
                favoriteEpisodes.value = favorites
            }.launchIn(viewModelScope)
        }
    }

    fun retry(id: Int, type: MediaType) {
        if (!loadStarted) {
            loadMediaDetail(id, type)
        } else {
            loadController.retry()
        }
    }

    fun toggleFavorite() {
        val detail = _state.value.mediaDetail ?: return
        val favorite = !isTitleFavorite.value
        isTitleFavorite.value = favorite
        applicationScope.launch {
            setFavoriteMediaUseCase(detail.id, detail.type, favorite, detail.title, detail.coverImageUrl)
        }
    }

    fun toggleEpisodeFavorite(episodeNumber: Int, episodeTitle: String, thumbnailUrl: String?) {
        viewModelScope.launch {
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val userId = getUserId()
            val existing = EpisodeFavorites.find(favoriteEpisodes.value, episodeNumber, episodeTitle)

            toggleFavoriteEpisodeUseCase(
                userId = userId,
                mediaId = currentDetail.id,
                episodeNumber = existing?.episodeNumber ?: episodeNumber,
                episodeTitle = existing?.episodeTitle ?: episodeTitle,
                thumbnailUrl = thumbnailUrl
            )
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
        applicationScope.launch {
            val currentDetail = _state.value.mediaDetail ?: return@launch
            val mediaType = currentDetail.type.toCore()

            val currentListEntry = _state.value.listEntry
            val isChangingStatus = currentListEntry != null && currentListEntry.status != status

            if (isChangingStatus && !MediaListValidator.isStatusAllowed(status, currentDetail.status)) {
                _events.trySend(DetailEvent.ShowError("detail_error_status_change|${currentDetail.status}"))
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
                mediaStatus = currentDetail.status,
                latestReleased = _state.value.latestReleased.takeIf { currentListEntry?.progress != progress }
            )
            if (validation is MediaListValidator.ValidationResult.Invalid) {
                _events.trySend(DetailEvent.ShowError(validationMessageKey(validation.error)))
                return@launch
            }

            if (!MediaListValidator.isScoreValid(score)) {
                _events.trySend(DetailEvent.ShowError("detail_error_invalid_score"))
                return@launch
            }

            if (!MediaListValidator.isNoteLengthValid(note)) {
                _events.trySend(DetailEvent.ShowError("detail_error_note_too_long"))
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
                studios = currentDetail.mainStudios.takeIf { currentDetail.type == MediaType.ANIME }
            )

            discardPendingProgress()

            val result = entryWriteMutex.withLock {
                if (currentDetail.isInList) {
                    updateListEntryUseCase(
                        mediaId = currentDetail.id,
                        mediaType = mediaType,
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
                        mediaId = currentDetail.id,
                        mediaType = mediaType,
                        status = status,
                        mediaInfo = mediaInfo,
                        progress = progress,
                        progressVolumes = progressVolumes,
                        score = score,
                        notes = note.takeIf { it.isNotBlank() },
                        startDate = startDate,
                        repeatCount = rewatches,
                        priority = priority,
                        idMal = currentDetail.idMal
                    )
                }
            }

            when (result) {
                is Result.Success -> {
                    knownInList.value = true
                    _state.update { currentState ->
                        currentState.copy(
                            mediaDetail = currentState.mediaDetail?.copy(
                                isInList = true
                            )
                        )
                    }
                    if (currentListEntry != null && isProgressJump(currentListEntry, progress, progressVolumes)) {
                        offerUndo(
                            currentListEntry,
                            progressUndoInfo(currentListEntry, progress, progressVolumes, status, null)
                        )
                    }
                }
                is Result.Failure -> {
                    _events.trySend(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
    }

    private fun currentTotal(): Int? {
        val currentDetail = _state.value.mediaDetail ?: return null
        return when (currentDetail.type.toCore()) {
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> currentDetail.episodes
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> currentDetail.chapters
        }
    }

    fun performProgressAction() {
        val currentEntry = _state.value.listEntry ?: return
        val currentDetail = _state.value.mediaDetail ?: return
        val total = currentTotal()
        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress

        val latestReleased = _state.value.latestReleased
        val action = MediaListValidator.getProgressAction(
            currentStatus = currentEntry.status,
            currentProgress = currentProgress,
            total = total,
            mediaStatus = currentDetail.status,
            latestReleased = latestReleased
        )

        when (action) {
            ProgressAction.START -> updateEntryNow(
                status = MediaListStatus.CURRENT,
                progress = MediaListValidator.getStartProgress(total, currentDetail.status, latestReleased)
            )
            ProgressAction.COMPLETE -> updateEntryNow(
                status = MediaListStatus.COMPLETED,
                progress = total ?: currentProgress,
                progressVolumes = completedVolumes(MediaListStatus.COMPLETED)
            )
            ProgressAction.INCREMENT -> setTemporaryProgress(currentProgress + 1)
            ProgressAction.NONE -> Unit
        }
    }

    fun decrementProgress() {
        val currentEntry = _state.value.listEntry ?: return
        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress

        if (MediaListValidator.canDecrementProgress(currentEntry.status, currentProgress)) {
            setTemporaryProgress(currentProgress - 1)
        }
    }

    fun changeStatus(newStatus: MediaListStatus) {
        val currentEntry = _state.value.listEntry ?: return
        val currentDetail = _state.value.mediaDetail ?: return
        if (newStatus == currentEntry.status) return

        if (!MediaListValidator.isStatusAllowed(newStatus, currentDetail.status)) {
            viewModelScope.launch {
                _events.trySend(DetailEvent.ShowError("detail_error_status_change|${currentDetail.status}"))
            }
            return
        }

        val total = currentTotal()
        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress
        val (adjustedProgress, shouldIncrementRewatches) = MediaListValidator.calculateStatusChangeAdjustments(
            previousStatus = currentEntry.status,
            newStatus = newStatus,
            currentProgress = currentProgress,
            totalProgress = total
        )
        val latestReleased = _state.value.latestReleased
        val maxAllowed = MediaListValidator.getMaxAllowedProgress(total, currentDetail.status, latestReleased)
        val newProgress = adjustedProgress.coerceAtMost(maxAllowed)

        val validation = MediaListValidator.validateStatusProgressConsistency(
            newStatus = newStatus,
            newProgress = newProgress,
            total = total,
            mediaStatus = currentDetail.status,
            latestReleased = latestReleased
        )
        if (validation is MediaListValidator.ValidationResult.Invalid) {
            viewModelScope.launch {
                _events.trySend(DetailEvent.ShowError(validationMessageKey(validation.error)))
            }
            return
        }

        updateEntryNow(
            status = newStatus,
            progress = newProgress,
            repeatCount = if (shouldIncrementRewatches) currentEntry.repeatCount + 1 else null,
            progressVolumes = completedVolumes(newStatus)
        )
    }

    fun setProgressTo(target: Int) {
        val currentEntry = _state.value.listEntry ?: return
        val currentDetail = _state.value.mediaDetail ?: return
        val update = MediaListValidator.resolveProgressJump(
            currentStatus = currentEntry.status,
            target = target,
            total = currentTotal(),
            mediaStatus = currentDetail.status,
            latestReleased = _state.value.latestReleased
        ) ?: return
        if (update.progress == currentEntry.progress && update.status == null) {
            discardPendingProgress()
            return
        }
        applyProgressJump(currentEntry, update)
    }

    fun catchUp() {
        val currentEntry = _state.value.listEntry ?: return
        val target = _state.value.latestReleased ?: return
        val currentProgress = _state.value.temporaryProgress ?: currentEntry.progress
        if (target <= currentProgress) return
        setProgressTo(target)
    }

    fun undoLastJump() {
        val snapshot = undoSnapshot ?: return
        undoSnapshot = null
        discardPendingProgress()

        applicationScope.launch {
            val result = entryWriteMutex.withLock {
                restoreListEntryUseCase(snapshot)
            }
            when (result) {
                is Result.Success -> _state.update { it.copy(listEntry = result.data) }
                is Result.Failure -> {
                    _events.trySend(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
    }

    private fun applyProgressJump(previous: MediaListEntry, update: ProgressUpdate) {
        val currentDetail = _state.value.mediaDetail ?: return
        val mediaType = currentDetail.type.toCore()
        discardPendingProgress()

        applicationScope.launch {
            val result = entryWriteMutex.withLock {
                updateListEntryUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType,
                    status = update.status,
                    progress = update.progress,
                    progressVolumes = update.status?.let { completedVolumes(it) }
                )
            }

            when (result) {
                is Result.Success -> {
                    _state.update { it.copy(listEntry = result.data) }
                    offerUndo(previous, progressUndoInfo(previous, update.progress, null, update.status, null))
                }
                is Result.Failure -> {
                    _events.trySend(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
    }

    private fun offerUndo(previous: MediaListEntry, info: ProgressUndoInfo) {
        undoSnapshot = previous
        _events.trySend(DetailEvent.ShowUndo(info))
    }

    private fun refreshLatestReleased() {
        latestReleasedRefreshJob?.cancel()
        val detail = _state.value.mediaDetail ?: return
        if (detail.type.toCore() != com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME) {
            _state.update { it.copy(latestReleased = null) }
            return
        }
        val nextAiring = detail.nextAiringEpisode
        val currentSeconds = Clock.System.now().epochSeconds
        val latest = MediaListValidator.latestReleasedEpisode(
            nextEpisode = nextAiring?.episode,
            nextAiringAtSeconds = nextAiring?.airingAt,
            total = detail.episodes,
            mediaStatus = detail.status,
            nowSeconds = currentSeconds
        )
        _state.update { it.copy(latestReleased = latest) }

        val airingAt = nextAiring?.airingAt ?: return
        if (airingAt <= currentSeconds) return
        latestReleasedRefreshJob = viewModelScope.launch {
            delay((airingAt - currentSeconds) * 1000L)
            refreshLatestReleased()
        }
    }

    private fun setTemporaryProgress(progress: Int) {
        _state.update { it.copy(temporaryProgress = progress) }
        progressConfirmJob?.cancel()
        progressConfirmJob = viewModelScope.launch {
            delay(PROGRESS_CONFIRM_DELAY_MS)
            confirmProgress()
        }
    }

    private fun discardPendingProgress() {
        progressConfirmJob?.cancel()
        progressConfirmJob = null
        _state.update { it.copy(temporaryProgress = null) }
    }

    fun confirmProgress() {
        progressConfirmJob?.cancel()
        progressConfirmJob = null
        val pendingProgress = _state.value.temporaryProgress ?: return
        val currentDetail = _state.value.mediaDetail ?: return
        val currentEntry = _state.value.listEntry ?: return
        val mediaType = currentDetail.type.toCore()

        if (pendingProgress == currentEntry.progress) {
            _state.update { it.copy(temporaryProgress = null) }
            return
        }

        applicationScope.launch {
            val result = entryWriteMutex.withLock {
                updateListEntryUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType,
                    progress = pendingProgress
                )
            }

            when (result) {
                is Result.Success -> {
                    _state.update { currentState ->
                        if (currentState.temporaryProgress == pendingProgress) {
                            currentState.copy(listEntry = result.data, temporaryProgress = null)
                        } else {
                            currentState.copy(listEntry = result.data)
                        }
                    }
                }
                is Result.Failure -> {
                    _state.update { currentState ->
                        if (currentState.temporaryProgress == pendingProgress) {
                            currentState.copy(temporaryProgress = null)
                        } else {
                            currentState
                        }
                    }
                    _events.trySend(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
    }

    private fun completedVolumes(newStatus: MediaListStatus): Int? {
        val currentDetail = _state.value.mediaDetail ?: return null
        val isManga = currentDetail.type.toCore() == com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA
        return if (isManga && newStatus == MediaListStatus.COMPLETED) currentDetail.volumes else null
    }

    private fun updateEntryNow(
        status: MediaListStatus,
        progress: Int,
        repeatCount: Int? = null,
        progressVolumes: Int? = null
    ) {
        val currentDetail = _state.value.mediaDetail ?: return
        val mediaType = currentDetail.type.toCore()
        discardPendingProgress()

        applicationScope.launch {
            val result = entryWriteMutex.withLock {
                updateListEntryUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType,
                    status = status,
                    progress = progress,
                    progressVolumes = progressVolumes,
                    repeatCount = repeatCount
                )
            }

            when (result) {
                is Result.Success -> {
                    _state.update { it.copy(listEntry = result.data) }
                }
                is Result.Failure -> {
                    _events.trySend(DetailEvent.ShowError("detail_error_save_failed|${result.exception.message}"))
                }
            }
        }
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

            discardPendingProgress()
            dismissDeleteDialog()

            val result = entryWriteMutex.withLock {
                removeFromListUseCase(
                    mediaId = currentDetail.id,
                    mediaType = mediaType
                )
            }

            when (result) {
                is Result.Success -> {
                    _events.trySend(DetailEvent.NavigateBack)
                }
                is Result.Failure -> {
                    _events.trySend(DetailEvent.ShowError("detail_error_delete_failed|${result.exception.message}"))
                }
            }
        }
    }

    override fun onCleared() {
        if (progressConfirmJob?.isActive == true) {
            confirmProgress()
        }
        super.onCleared()
    }

    private companion object {
        const val PROGRESS_CONFIRM_DELAY_MS = 2500L
        const val CLOCK_TICK_MS = 60_000L
    }
}
