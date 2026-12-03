package com.yumedev.seijakulistkmp.features.tracking.domain.validator

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressAction
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressUpdate
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ValidationError

object MediaListValidator {

    const val MAX_UNKNOWN_PROGRESS = 9999

    fun getMaxAllowedProgress(
        total: Int?,
        mediaStatus: String?,
        latestReleased: Int? = null
    ): Int {
        val isReleasing = isReleasing(mediaStatus)
        if (isReleasing && latestReleased != null) {
            val capped = if (total != null) latestReleased.coerceAtMost(total) else latestReleased
            return capped.coerceAtLeast(0)
        }
        if (total == null) return MAX_UNKNOWN_PROGRESS
        return if (isReleasing) (total - 1).coerceAtLeast(0) else total
    }

    fun latestReleasedEpisode(
        nextEpisode: Int?,
        nextAiringAtSeconds: Long?,
        total: Int?,
        mediaStatus: String?,
        nowSeconds: Long
    ): Int? {
        if (nextEpisode != null) {
            val hasAired = nextAiringAtSeconds != null && nextAiringAtSeconds <= nowSeconds
            val aired = if (hasAired) nextEpisode else nextEpisode - 1
            val capped = if (total != null) aired.coerceAtMost(total) else aired
            return capped.coerceAtLeast(0)
        }
        if (mediaStatus?.uppercase() == "FINISHED" && total != null) return total
        return null
    }

    fun resolveIncrement(
        currentStatus: MediaListStatus,
        currentProgress: Int,
        total: Int?,
        mediaStatus: String?
    ): ProgressUpdate? {
        if (!canIncrementProgress(currentStatus, currentProgress, total, mediaStatus)) return null
        val newProgress = currentProgress + 1
        val shouldComplete = total != null && newProgress >= total &&
            isStatusAllowed(MediaListStatus.COMPLETED, mediaStatus)
        return ProgressUpdate(
            progress = newProgress,
            status = if (shouldComplete) MediaListStatus.COMPLETED else null
        )
    }

    fun canJumpProgress(currentStatus: MediaListStatus): Boolean {
        return currentStatus != MediaListStatus.COMPLETED
    }

    fun resolveProgressJump(
        currentStatus: MediaListStatus,
        target: Int,
        total: Int?,
        mediaStatus: String?,
        latestReleased: Int? = null
    ): ProgressUpdate? {
        if (!canJumpProgress(currentStatus)) return null
        val max = getMaxAllowedProgress(total, mediaStatus, latestReleased)
        if (target < 0 || target > max) return null

        val reachesTotal = total != null && target >= total
        val newStatus = when {
            reachesTotal && isStatusAllowed(MediaListStatus.COMPLETED, mediaStatus) -> MediaListStatus.COMPLETED
            currentStatus == MediaListStatus.PLANNING && target > 0 &&
                isStatusAllowed(MediaListStatus.CURRENT, mediaStatus) -> MediaListStatus.CURRENT
            currentStatus == MediaListStatus.PLANNING && target > 0 -> return null
            else -> null
        }
        return ProgressUpdate(progress = target, status = newStatus)
    }

    private fun isReleasing(mediaStatus: String?): Boolean {
        val normalized = mediaStatus?.uppercase()
        return normalized == "RELEASING" || normalized == "PUBLISHING"
    }

    fun isStatusAllowed(
        listStatus: MediaListStatus,
        mediaStatus: String?
    ): Boolean {
        return when (mediaStatus?.uppercase()) {
            "NOT_YET_RELEASED" -> {
                listStatus == MediaListStatus.PLANNING
            }
            "RELEASING", "PUBLISHING" -> {
                listStatus != MediaListStatus.COMPLETED &&
                listStatus != MediaListStatus.REPEATING
            }
            "FINISHED" -> {
                true
            }
            "CANCELLED" -> {
                listStatus == MediaListStatus.PLANNING ||
                listStatus == MediaListStatus.PAUSED ||
                listStatus == MediaListStatus.DROPPED
            }
            else -> {
                true
            }
        }
    }

    fun getAvailableStatuses(
        mediaStatus: String?,
        mediaType: MediaType
    ): List<MediaListStatus> {
        return when (mediaStatus?.uppercase()) {
            "NOT_YET_RELEASED" -> {
                listOf(MediaListStatus.PLANNING)
            }
            "RELEASING", "PUBLISHING" -> {
                listOf(
                    MediaListStatus.CURRENT,
                    MediaListStatus.PLANNING,
                    MediaListStatus.PAUSED,
                    MediaListStatus.DROPPED
                )
            }
            "FINISHED" -> {
                listOf(
                    MediaListStatus.CURRENT,
                    MediaListStatus.COMPLETED,
                    MediaListStatus.PLANNING,
                    MediaListStatus.PAUSED,
                    MediaListStatus.DROPPED,
                    MediaListStatus.REPEATING
                )
            }
            "CANCELLED" -> {
                listOf(
                    MediaListStatus.PLANNING,
                    MediaListStatus.PAUSED,
                    MediaListStatus.DROPPED
                )
            }
            null, "" -> {
                listOf(
                    MediaListStatus.CURRENT,
                    MediaListStatus.COMPLETED,
                    MediaListStatus.PLANNING,
                    MediaListStatus.PAUSED,
                    MediaListStatus.DROPPED
                )
            }
            else -> {
                listOf(
                    MediaListStatus.CURRENT,
                    MediaListStatus.COMPLETED,
                    MediaListStatus.PLANNING,
                    MediaListStatus.PAUSED,
                    MediaListStatus.DROPPED
                )
            }
        }
    }

    fun isProgressValid(
        progress: Int,
        total: Int?,
        status: MediaListStatus
    ): Boolean {
        if (progress < 0) return false

        if (total != null && progress > total) return false

        if (status == MediaListStatus.PLANNING && progress > 0) return false

        if (status == MediaListStatus.COMPLETED && total != null && progress != total) return false

        return true
    }

    fun canIncrementProgress(
        currentStatus: MediaListStatus,
        currentProgress: Int,
        total: Int?,
        mediaStatus: String? = null,
        latestReleased: Int? = null
    ): Boolean {
        if (currentStatus != MediaListStatus.CURRENT &&
            currentStatus != MediaListStatus.REPEATING) {
            return false
        }

        return currentProgress < getMaxAllowedProgress(total, mediaStatus, latestReleased)
    }

    fun canDecrementProgress(
        currentStatus: MediaListStatus,
        currentProgress: Int
    ): Boolean {
        if (currentStatus != MediaListStatus.CURRENT &&
            currentStatus != MediaListStatus.REPEATING) {
            return false
        }
        return currentProgress > 0
    }

    fun getStartProgress(total: Int?, mediaStatus: String?, latestReleased: Int? = null): Int {
        return 1.coerceAtMost(getMaxAllowedProgress(total, mediaStatus, latestReleased))
    }

    fun getProgressAction(
        currentStatus: MediaListStatus,
        currentProgress: Int,
        total: Int?,
        mediaStatus: String?,
        latestReleased: Int? = null
    ): ProgressAction {
        if (currentStatus == MediaListStatus.PLANNING) {
            return if (isStatusAllowed(MediaListStatus.CURRENT, mediaStatus)) {
                ProgressAction.START
            } else {
                ProgressAction.NONE
            }
        }
        if (currentStatus != MediaListStatus.CURRENT &&
            currentStatus != MediaListStatus.REPEATING) {
            return ProgressAction.NONE
        }
        val canComplete = isStatusAllowed(MediaListStatus.COMPLETED, mediaStatus)
        if (canComplete && total != null && total > 0 && currentProgress >= total - 1) {
            return ProgressAction.COMPLETE
        }
        return if (canIncrementProgress(currentStatus, currentProgress, total, mediaStatus, latestReleased)) {
            ProgressAction.INCREMENT
        } else {
            ProgressAction.NONE
        }
    }

    fun isScoreValid(score: Float?): Boolean {
        return score == null || score in 0f..10f
    }

    fun isNoteLengthValid(note: String): Boolean {
        return note.length <= 500
    }

    fun getAutoStatusOnCompletion(
        currentStatus: MediaListStatus,
        mediaStatus: String?
    ): MediaListStatus {
        return if (mediaStatus?.uppercase() == "FINISHED" ||
                   mediaStatus?.uppercase() == "RELEASING" ||
                   mediaStatus?.uppercase() == "PUBLISHING") {
            MediaListStatus.COMPLETED
        } else {
            currentStatus
        }
    }

    fun calculateStatusChangeAdjustments(
        previousStatus: MediaListStatus,
        newStatus: MediaListStatus,
        currentProgress: Int,
        totalProgress: Int?
    ): Pair<Int, Boolean> {
        if (previousStatus == MediaListStatus.COMPLETED &&
            (newStatus == MediaListStatus.CURRENT || newStatus == MediaListStatus.REPEATING)) {
            return Pair(0, true)
        }

        if (newStatus == MediaListStatus.PLANNING) {
            return Pair(0, false)
        }

        if (newStatus == MediaListStatus.COMPLETED && totalProgress != null) {
            return Pair(totalProgress, false)
        }

        return Pair(currentProgress, false)
    }

    fun validateStatusProgressConsistency(
        newStatus: MediaListStatus,
        newProgress: Int,
        total: Int?,
        mediaStatus: String? = null,
        latestReleased: Int? = null
    ): ValidationResult {
        if (newStatus == MediaListStatus.PLANNING && newProgress > 0) {
            return ValidationResult.Invalid(ValidationError.ProgressNotZeroForPlanning)
        }

        if (newStatus == MediaListStatus.COMPLETED && total != null && newProgress != total) {
            return ValidationResult.Invalid(ValidationError.ProgressNotCompleteForCompleted)
        }

        if (newProgress < 0) {
            return ValidationResult.Invalid(ValidationError.ProgressNegative)
        }

        val maxAllowed = getMaxAllowedProgress(total, mediaStatus, latestReleased)
        if (newProgress > maxAllowed) {
            val error = if (isReleasing(mediaStatus) || total == null) {
                ValidationError.ProgressExceedsMaxAllowed(maxAllowed)
            } else {
                ValidationError.ProgressExceedsTotal
            }
            return ValidationResult.Invalid(error)
        }

        return ValidationResult.Valid
    }

    sealed class ValidationResult {
        data object Valid : ValidationResult()
        data class Invalid(val error: ValidationError) : ValidationResult()
    }
}
