package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteMediaDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.data.repository.FavoriteMediaRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoriteMediaRepositoryImplTest {

    @Test
    fun markAndUnmarkFavorite() = runTest {
        val dao = FakeFavoriteMediaDao()
        val repository = FavoriteMediaRepositoryImpl(dao, now = { 42L })

        assertFalse(repository.observeIsFavorite(5, MediaType.ANIME).first())

        repository.setFavorite(5, MediaType.ANIME, true)
        assertTrue(repository.observeIsFavorite(5, MediaType.ANIME).first())
        assertFalse(repository.observeIsFavorite(5, MediaType.MANGA).first())
        assertEquals(42L, dao.rows.value.single().addedAt)

        repository.setFavorite(5, MediaType.ANIME, false)
        assertFalse(repository.observeIsFavorite(5, MediaType.ANIME).first())
    }

    private class FakeFavoriteMediaDao : FavoriteMediaDao {
        val rows = MutableStateFlow<List<FavoriteMediaEntity>>(emptyList())

        override suspend fun insert(entity: FavoriteMediaEntity) {
            rows.value = rows.value.filterNot { it.mediaId == entity.mediaId && it.mediaType == entity.mediaType } + entity
        }

        override suspend fun delete(mediaId: Int, mediaType: String) {
            rows.value = rows.value.filterNot { it.mediaId == mediaId && it.mediaType == mediaType }
        }

        override fun observeIsFavorite(mediaId: Int, mediaType: String): Flow<Boolean> =
            rows.map { list -> list.any { it.mediaId == mediaId && it.mediaType == mediaType } }

        override suspend fun isFavorite(mediaId: Int, mediaType: String): Boolean =
            rows.value.any { it.mediaId == mediaId && it.mediaType == mediaType }
    }
}
