package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.CheckAchievementsUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddToListUseCase(
    private val repository: MediaListRepository,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase,
    private val updateProfileStatisticsUseCase: UpdateProfileStatisticsUseCase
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

            val userId = getUserId()

            checkAchievementsUseCase(
                userId = userId,
                trigger = AchievementTrigger.MediaAdded(
                    mediaId = mediaId,
                    mediaType = mediaType
                )
            )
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
