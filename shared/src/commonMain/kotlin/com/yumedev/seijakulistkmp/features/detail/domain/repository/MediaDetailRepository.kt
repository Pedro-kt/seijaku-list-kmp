package com.yumedev.seijakulistkmp.features.detail.domain.repository

import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.flow.Flow

interface MediaDetailRepository {
    fun observeDetail(id: Int, type: MediaType): Flow<DetailLoad>
    suspend fun getAnimeDetail(id: Int): Result<MediaDetail>
    suspend fun getMangaDetail(id: Int): Result<MediaDetail>
}
