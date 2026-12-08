package com.yumedev.seijakulistkmp.features.search.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class ListKey(val mediaId: Int, val mediaType: MediaType)

class ObserveListStatusesUseCase(
    private val mediaListRepository: MediaListRepository
) {
    operator fun invoke(): Flow<Map<ListKey, MediaListStatus>> = combine(
        mediaListRepository.observeList(MediaType.ANIME),
        mediaListRepository.observeList(MediaType.MANGA)
    ) { anime, manga ->
        (anime + manga).associate { ListKey(it.mediaId, it.mediaType) to it.status }
    }
}
