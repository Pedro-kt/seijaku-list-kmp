package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.review.RequestReviewIfEligibleUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository

class AddToListUseCase(
    private val repository: MediaListRepository,
    private val updateProfileStatisticsUseCase: UpdateProfileStatisticsUseCase,
    private val requestReviewIfEligible: RequestReviewIfEligibleUseCase
) {
    suspend operator fun invoke(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus,
        mediaInfo: CachedMediaInfo,
        progress: Int? = null,
        progressVolumes: Int? = null,
        score: Float? = null,
        startDate: String? = null,
        notes: String? = null,
        repeatCount: Int? = null,
        priority: MediaListPriority? = null,
        idMal: Int? = null
    ): Result<MediaListEntry> {
        val result = repository.addToList(
            mediaId = mediaId,
            mediaType = mediaType,
            status = status,
            mediaInfo = mediaInfo,
            progress = progress,
            progressVolumes = progressVolumes,
            score = score,
            startDate = startDate,
            notes = notes,
            repeatCount = repeatCount,
            priority = priority,
            idMal = idMal
        )

        if (result is Result.Success) {
            updateProfileStatisticsUseCase()
            if (result.data.status == MediaListStatus.COMPLETED) {
                requestReviewIfEligible()
            }
        }

        return result
    }
}
