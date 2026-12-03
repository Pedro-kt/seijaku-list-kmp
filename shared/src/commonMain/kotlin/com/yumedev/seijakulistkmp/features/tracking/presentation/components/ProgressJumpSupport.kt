package com.yumedev.seijakulistkmp.features.tracking.presentation.components

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ValidationError
import org.jetbrains.compose.resources.getString
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.progress_undo_change
import seijakulistkmp.shared.generated.resources.progress_undo_completed
import seijakulistkmp.shared.generated.resources.progress_undo_with_title
import seijakulistkmp.shared.generated.resources.progress_unit_chapter
import seijakulistkmp.shared.generated.resources.progress_unit_episode
import seijakulistkmp.shared.generated.resources.progress_unit_volume
import kotlin.math.abs

private const val UNDO_TITLE_MAX_LENGTH = 28

enum class ProgressUnit { EPISODE, CHAPTER, VOLUME }

data class ProgressUndoInfo(
    val title: String?,
    val unit: ProgressUnit,
    val from: Int,
    val to: Int,
    val completed: Boolean
)

fun isProgressJump(previous: MediaListEntry, progress: Int, progressVolumes: Int?): Boolean {
    val progressDelta = abs(progress - previous.progress)
    val volumesDelta = abs((progressVolumes ?: 0) - (previous.progressVolumes ?: 0))
    return progressDelta > 1 || volumesDelta > 1
}

fun progressUndoInfo(
    previous: MediaListEntry,
    progress: Int,
    progressVolumes: Int?,
    newStatus: MediaListStatus?,
    title: String?
): ProgressUndoInfo {
    val completed = newStatus == MediaListStatus.COMPLETED && previous.status != MediaListStatus.COMPLETED
    val progressChanged = progress != previous.progress
    return if (progressChanged || progressVolumes == null) {
        ProgressUndoInfo(
            title = title,
            unit = if (previous.mediaType == MediaType.ANIME) ProgressUnit.EPISODE else ProgressUnit.CHAPTER,
            from = previous.progress,
            to = progress,
            completed = completed
        )
    } else {
        ProgressUndoInfo(
            title = title,
            unit = ProgressUnit.VOLUME,
            from = previous.progressVolumes ?: 0,
            to = progressVolumes,
            completed = completed
        )
    }
}

suspend fun progressUndoMessage(info: ProgressUndoInfo): String {
    val unit = getString(
        when (info.unit) {
            ProgressUnit.EPISODE -> Res.string.progress_unit_episode
            ProgressUnit.CHAPTER -> Res.string.progress_unit_chapter
            ProgressUnit.VOLUME -> Res.string.progress_unit_volume
        }
    )
    val change = if (info.completed) {
        getString(Res.string.progress_undo_completed, unit, info.to)
    } else {
        getString(Res.string.progress_undo_change, unit, info.from, info.to)
    }
    val title = info.title?.takeIf { it.isNotBlank() }?.let {
        if (it.length > UNDO_TITLE_MAX_LENGTH) it.take(UNDO_TITLE_MAX_LENGTH).trimEnd() + "…" else it
    } ?: return change
    return getString(Res.string.progress_undo_with_title, title, change)
}

fun validationMessageKey(error: ValidationError): String = when (error) {
    is ValidationError.ProgressNotZeroForPlanning -> "detail_validation_progress_zero_planning"
    is ValidationError.ProgressNotCompleteForCompleted -> "detail_validation_progress_complete"
    is ValidationError.ProgressNegative -> "detail_validation_progress_negative"
    is ValidationError.ProgressExceedsMaxAllowed -> "detail_validation_progress_exceeds_max|${error.maxAllowed}"
    is ValidationError.ProgressExceedsTotal -> "detail_validation_progress_exceeds_total"
}
