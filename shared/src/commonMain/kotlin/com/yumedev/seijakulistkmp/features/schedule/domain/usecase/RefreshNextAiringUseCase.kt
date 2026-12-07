package com.yumedev.seijakulistkmp.features.schedule.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.first

class RefreshNextAiringUseCase(
    private val mediaListRepository: MediaListRepository,
    private val nextAiringRepository: NextAiringRepository
) {
    suspend operator fun invoke(force: Boolean = false): Result<Unit> {
        val watchingIds = mediaListRepository
            .observeList(MediaType.ANIME, MediaListStatus.CURRENT)
            .first()
            .map { it.mediaId }
            .toSet()
        return nextAiringRepository.refresh(watchingIds, force)
    }
}
