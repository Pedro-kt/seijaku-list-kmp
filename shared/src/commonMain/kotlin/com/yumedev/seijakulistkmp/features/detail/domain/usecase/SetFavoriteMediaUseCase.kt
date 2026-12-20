package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository

class SetFavoriteMediaUseCase(
    private val repository: FavoriteMediaRepository
) {
    suspend operator fun invoke(
        id: Int,
        type: MediaType,
        favorite: Boolean,
        title: String?,
        coverImageUrl: String?
    ) = repository.setFavorite(id, type, favorite, title, coverImageUrl)
}
