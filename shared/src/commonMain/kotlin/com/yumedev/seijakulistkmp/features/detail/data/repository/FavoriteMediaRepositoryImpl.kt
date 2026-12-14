package com.yumedev.seijakulistkmp.features.detail.data.repository

import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteMediaDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.Clock

class FavoriteMediaRepositoryImpl(
    private val dao: FavoriteMediaDao,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : FavoriteMediaRepository {

    override fun observeIsFavorite(id: Int, type: MediaType): Flow<Boolean> =
        dao.observeIsFavorite(id, type.name).distinctUntilChanged()

    override suspend fun setFavorite(id: Int, type: MediaType, favorite: Boolean) {
        if (favorite) {
            dao.insert(FavoriteMediaEntity(mediaId = id, mediaType = type.name, addedAt = now()))
        } else {
            dao.delete(id, type.name)
        }
    }
}
