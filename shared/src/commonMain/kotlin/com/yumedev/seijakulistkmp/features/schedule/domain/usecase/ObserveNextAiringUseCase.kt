package com.yumedev.seijakulistkmp.features.schedule.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveNextAiringUseCase(
    private val mediaListRepository: MediaListRepository,
    private val nextAiringRepository: NextAiringRepository
) {
    operator fun invoke(): Flow<Map<Int, NextAiring>> =
        combine(
            mediaListRepository.observeList(MediaType.ANIME, MediaListStatus.CURRENT),
            nextAiringRepository.observeNextAiring()
        ) { watching, nextAiring ->
            val watchingIds = watching.map { it.mediaId }.toSet()
            nextAiring.filterKeys { it in watchingIds }
        }
}
