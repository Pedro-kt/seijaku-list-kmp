package com.yumedev.seijakulistkmp.features.detail.domain.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteMedia
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.flow.Flow

interface FavoriteMediaRepository {
    fun observeIsFavorite(id: Int, type: MediaType): Flow<Boolean>
    fun observeAll(type: MediaType): Flow<List<FavoriteMedia>>
    suspend fun setFavorite(id: Int, type: MediaType, favorite: Boolean, title: String?, coverImageUrl: String?)
    suspend fun syncWithCloud(): Result<Unit>
    suspend fun uploadPending()
    suspend fun pendingCount(): Int
    suspend fun getMissingMetadata(): List<FavoriteMedia>
    suspend fun updateMetadata(id: Int, type: MediaType, title: String, coverImageUrl: String?)
}
