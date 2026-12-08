package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.utils.ToastManager
import com.yumedev.seijakulistkmp.features.detail.presentation.components.AddToListBottomSheet
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListEvent
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListUiState
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.list_add_failed
import seijakulistkmp.shared.generated.resources.list_added_success
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType as DetailMediaType

fun MediaType.toDetailMediaType(): DetailMediaType = when (this) {
    MediaType.ANIME -> DetailMediaType.ANIME
    MediaType.MANGA -> DetailMediaType.MANGA
}

@Composable
fun AddToListSheetHost(
    state: AddToListUiState,
    toastManager: ToastManager,
    onDismiss: () -> Unit,
    onEventConsumed: () -> Unit,
    onSave: (
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) -> Unit
) {
    val savedMessage = stringResource(Res.string.list_added_success)
    val failedMessage = stringResource(Res.string.list_add_failed)

    LaunchedEffect(state.event) {
        when (state.event) {
            AddToListEvent.SAVED -> toastManager.showToast(savedMessage)
            AddToListEvent.FAILED -> toastManager.showToast(failedMessage)
            null -> return@LaunchedEffect
        }
        onEventConsumed()
    }

    val item = state.item ?: return
    val entry = state.existingEntry
    AddToListBottomSheet(
        mediaTitle = item.title,
        mediaType = item.mediaType,
        mediaStatus = item.status,
        totalEpisodes = item.episodes,
        totalChapters = item.chapters,
        totalVolumes = item.volumes,
        currentProgress = entry?.progress ?: 0,
        currentProgressVolumes = entry?.progressVolumes,
        currentScore = entry?.score,
        currentStatus = entry?.status,
        currentNote = entry?.notes.orEmpty(),
        currentStartDate = entry?.startDate,
        currentRewatches = entry?.repeatCount ?: 0,
        currentPriority = entry?.priority ?: MediaListPriority.MEDIUM,
        onDismiss = onDismiss,
        onSave = onSave
    )
}
