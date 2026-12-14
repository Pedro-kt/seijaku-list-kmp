package com.yumedev.seijakulistkmp.features.detail.domain.repository

import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.flow.Flow

interface FavoriteMediaRepository {
    fun observeIsFavorite(id: Int, type: MediaType): Flow<Boolean>
    suspend fun setFavorite(id: Int, type: MediaType, favorite: Boolean)
}
