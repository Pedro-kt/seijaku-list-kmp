package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.review.RequestReviewIfEligibleUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository

class UpdateListEntryUseCase(
    private val repository: MediaListRepository,
    private val updateProfileStatisticsUseCase: UpdateProfileStatisticsUseCase,
    private val requestReviewIfEligible: RequestReviewIfEligibleUseCase
) {
    suspend operator fun invoke(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus? = null,
        progress: Int? = null,
        progressVolumes: Int? = null,
        score: Float? = null,
        startDate: String? = null,
        finishDate: String? = null,
        notes: String? = null,
        repeatCount: Int? = null,
        priority: MediaListPriority? = null,
        mediaStatus: String? = null
    ): Result<MediaListEntry> {
        if (mediaStatus != null &&
            status == null && progress == null && progressVolumes == null &&
            score == null && startDate == null && finishDate == null &&
            notes == null && repeatCount == null && priority == null
        ) {
            return repository.updateCachedMediaStatus(mediaId, mediaType, mediaStatus)
        }

        val mayComplete = status != null || progress != null || progressVolumes != null
        val previousStatus = if (mayComplete) {
            (repository.getEntry(mediaId, mediaType) as? Result.Success)?.data?.status
        } else {
            null
        }

        val result = repository.updateEntry(
            mediaId, mediaType, status, progress, progressVolumes,
            score, startDate, finishDate, notes, repeatCount, priority, mediaStatus
        )

        if (result is Result.Success) {
            updateProfileStatisticsUseCase()
            if (mayComplete &&
                result.data.status == MediaListStatus.COMPLETED &&
                previousStatus != MediaListStatus.COMPLETED
            ) {
                requestReviewIfEligible()
            }
        }

        return result
    }
}
