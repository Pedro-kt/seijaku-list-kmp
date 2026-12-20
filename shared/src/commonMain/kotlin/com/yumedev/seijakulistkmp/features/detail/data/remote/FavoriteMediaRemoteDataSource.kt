package com.yumedev.seijakulistkmp.features.detail.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.data.remote.dto.FavoriteMediaDto

interface FavoriteMediaRemoteDataSource {
    suspend fun save(uid: String, favorite: FavoriteMediaDto): Result<Unit>
    suspend fun delete(uid: String, mediaId: Int, mediaType: String): Result<Unit>
    suspend fun getAll(uid: String): Result<List<FavoriteMediaDto>>
}
