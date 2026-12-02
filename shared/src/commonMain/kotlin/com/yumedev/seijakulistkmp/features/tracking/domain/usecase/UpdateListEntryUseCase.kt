package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.CheckAchievementsUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class UpdateListEntryUseCase(
    private val repository: MediaListRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase,
    private val updateProfileStatisticsUseCase: UpdateProfileStatisticsUseCase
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

        val result = repository.updateEntry(
            mediaId, mediaType, status, progress, progressVolumes,
            score, startDate, finishDate, notes, repeatCount, priority, mediaStatus
        )

        if (result is Result.Success) {
            updateProfileStatisticsUseCase()

            val userId = getUserId()
            val entryId = result.data.id.toLong()

            if (progress != null) {
                checkAchievementsUseCase(
                    userId = userId,
                    trigger = AchievementTrigger.ProgressUpdated(
                        entryId = entryId,
                        newProgress = progress
                    )
                )
            }

            if (status == MediaListStatus.COMPLETED) {
                checkAchievementsUseCase(
                    userId = userId,
                    trigger = AchievementTrigger.MediaCompleted(entryId = entryId)
                )
            }

            if (score != null && score > 0f) {
                checkAchievementsUseCase(
                    userId = userId,
                    trigger = AchievementTrigger.RatingGiven(
                        entryId = entryId,
                        score = score
                    )
                )
            }
        }

        return result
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
}
