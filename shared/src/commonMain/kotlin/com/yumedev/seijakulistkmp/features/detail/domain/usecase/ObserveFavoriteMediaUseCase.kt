package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteMediaUseCase(
    private val repository: FavoriteMediaRepository
) {
    operator fun invoke(id: Int, type: MediaType): Flow<Boolean> = repository.observeIsFavorite(id, type)
}
