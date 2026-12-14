package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.MediaDetailRepository
import kotlinx.coroutines.flow.Flow

class ObserveMediaDetailUseCase(
    private val repository: MediaDetailRepository
) {
    operator fun invoke(id: Int, type: MediaType): Flow<DetailLoad> = repository.observeDetail(id, type)
}
