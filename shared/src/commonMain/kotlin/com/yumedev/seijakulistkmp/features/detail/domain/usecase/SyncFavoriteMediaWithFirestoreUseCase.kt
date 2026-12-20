package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository

class SyncFavoriteMediaWithFirestoreUseCase(
    private val repository: FavoriteMediaRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.syncWithCloud()
}
