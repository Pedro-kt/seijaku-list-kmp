package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteMedia
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import kotlinx.coroutines.flow.Flow

class ObserveFavoriteMediaListUseCase(
    private val repository: FavoriteMediaRepository
) {
    operator fun invoke(type: MediaType): Flow<List<FavoriteMedia>> = repository.observeAll(type)
}
