package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteMediaDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.data.remote.FavoriteMediaRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.dto.FavoriteMediaDto
import com.yumedev.seijakulistkmp.features.detail.data.repository.FavoriteMediaRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FavoriteMediaRepositoryImplTest {

    private fun TestScope.repository(
        dao: FakeFavoriteMediaDao,
        remote: FakeFavoriteMediaRemote,
        uid: String? = UID,
        clock: () -> Long = { 42L },
        scope: CoroutineScope = this
    ) = FavoriteMediaRepositoryImpl(
        dao = dao,
        remote = remote,
        currentUserId = { uid },
        scope = scope,
        now = clock
    )

    @Test
    fun markAndUnmarkWithoutSessionStaysLocal() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        val repository = repository(dao, remote, uid = null)

        assertFalse(repository.observeIsFavorite(5, MediaType.ANIME).first())

        repository.setFavorite(5, MediaType.ANIME, true, "Title", "cover")
        advanceUntilIdle()
        assertTrue(repository.observeIsFavorite(5, MediaType.ANIME).first())
        assertFalse(repository.observeIsFavorite(5, MediaType.MANGA).first())
        assertEquals(42L, dao.rows.value.single().addedAt)
        assertNull(dao.rows.value.single().syncedAt)

        repository.setFavorite(5, MediaType.ANIME, false, null, null)
        advanceUntilIdle()
        assertFalse(repository.observeIsFavorite(5, MediaType.ANIME).first())
        assertEquals(0, remote.calls)
    }

    @Test
    fun markUploadsAndMarksSynced() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        val repository = repository(dao, remote)

        repository.setFavorite(7, MediaType.MANGA, true, "Berserk", "cover")
        advanceUntilIdle()

        val stored = remote.store.getValue(7 to "MANGA")
        assertEquals("Berserk", stored.title)
        assertEquals("cover", stored.coverImageUrl)
        assertNotNull(dao.rows.value.single().syncedAt)
        assertEquals(0, repository.pendingCount())
    }

    @Test
    fun unmarkDeletesRemote() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        val repository = repository(dao, remote)

        repository.setFavorite(7, MediaType.ANIME, true, "A", null)
        advanceUntilIdle()
        repository.setFavorite(7, MediaType.ANIME, false, null, null)
        advanceUntilIdle()

        assertTrue(remote.store.isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun quickMarkThenUnmarkLeavesNothingInCloud() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        val repository = repository(dao, remote)

        repository.setFavorite(1, MediaType.ANIME, true, "A", null)
        repository.setFavorite(1, MediaType.ANIME, false, null, null)
        advanceUntilIdle()

        assertTrue(remote.store.isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun quickUnmarkThenRemarkKeepsCloudDocument() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        var time = 10L
        val repository = repository(dao, remote, clock = { time++ })

        repository.setFavorite(1, MediaType.ANIME, true, "A", null)
        advanceUntilIdle()
        repository.setFavorite(1, MediaType.ANIME, false, null, null)
        repository.setFavorite(1, MediaType.ANIME, true, "A", null)
        advanceUntilIdle()

        assertTrue(remote.store.containsKey(1 to "ANIME"))
        assertNotNull(dao.rows.value.single().syncedAt)
    }

    @Test
    fun failedUploadStaysPendingUntilRetried() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote().apply { failSaves = true }
        val repository = repository(dao, remote)

        repository.setFavorite(3, MediaType.ANIME, true, "A", null)
        advanceUntilIdle()
        assertEquals(1, repository.pendingCount())

        remote.failSaves = false
        repository.uploadPending()
        assertEquals(0, repository.pendingCount())
        assertTrue(remote.store.containsKey(3 to "ANIME"))
    }

    @Test
    fun syncDownloadsCloudOnlyFavorites() = runTest {
        val dao = FakeFavoriteMediaDao()
        val remote = FakeFavoriteMediaRemote()
        remote.store[9 to "ANIME"] = FavoriteMediaDto(9, "ANIME", "Cloud", "c", addedAt = 5L, syncedAt = 6L)
        val repository = repository(dao, remote)

        assertTrue(repository.syncWithCloud() is Result.Success)

        val row = dao.rows.value.single()
        assertEquals(9, row.mediaId)
        assertEquals("Cloud", row.title)
        assertEquals(6L, row.syncedAt)
        assertTrue(repository.observeIsFavorite(9, MediaType.ANIME).first())
    }

    @Test
    fun syncProducesUnionOfLocalAndCloud() = runTest {
        val dao = FakeFavoriteMediaDao()
        dao.rows.value = listOf(FavoriteMediaEntity(1, "ANIME", 1L, "Local", null, null))
        val remote = FakeFavoriteMediaRemote()
        remote.store[2 to "MANGA"] = FavoriteMediaDto(2, "MANGA", "Cloud", null, addedAt = 2L, syncedAt = 3L)
        val repository = repository(dao, remote)

        repository.syncWithCloud()

        assertEquals(setOf(1 to "ANIME", 2 to "MANGA"), dao.rows.value.map { it.mediaId to it.mediaType }.toSet())
        assertEquals(setOf(1 to "ANIME", 2 to "MANGA"), remote.store.keys)
        assertEquals(0, repository.pendingCount())
    }

    @Test
    fun syncFillsMissingMetadataFromCloud() = runTest {
        val dao = FakeFavoriteMediaDao()
        dao.rows.value = listOf(FavoriteMediaEntity(4, "ANIME", 1L, null, null, 2L))
        val remote = FakeFavoriteMediaRemote()
        remote.store[4 to "ANIME"] = FavoriteMediaDto(4, "ANIME", "Named", "cover", addedAt = 1L, syncedAt = 2L)
        val repository = repository(dao, remote)

        repository.syncWithCloud()

        assertEquals("Named", dao.rows.value.single().title)
        assertEquals("cover", dao.rows.value.single().coverImageUrl)
    }

    @Test
    fun syncWithoutSessionFails() = runTest {
        val repository = repository(FakeFavoriteMediaDao(), FakeFavoriteMediaRemote(), uid = null)

        assertTrue(repository.syncWithCloud() is Result.Failure)
    }

    @Test
    fun syncFailureKeepsLocalData() = runTest {
        val dao = FakeFavoriteMediaDao()
        dao.rows.value = listOf(FavoriteMediaEntity(1, "ANIME", 1L, "Local", null, null))
        val remote = FakeFavoriteMediaRemote().apply { failGetAll = true }
        val repository = repository(dao, remote)

        assertTrue(repository.syncWithCloud() is Result.Failure)
        assertEquals(1, dao.rows.value.size)
        assertEquals(1, repository.pendingCount())
    }

    @Test
    fun observeAllFiltersByTypeNewestFirst() = runTest {
        val dao = FakeFavoriteMediaDao()
        dao.rows.value = listOf(
            FavoriteMediaEntity(1, "ANIME", 10L, "Old", null, null),
            FavoriteMediaEntity(2, "MANGA", 20L, "Manga", null, null),
            FavoriteMediaEntity(3, "ANIME", 30L, "New", null, null)
        )
        val repository = repository(dao, FakeFavoriteMediaRemote())

        val anime = repository.observeAll(MediaType.ANIME).first()

        assertEquals(listOf(3, 1), anime.map { it.id })
    }

    @Test
    fun updateMetadataMarksRowPending() = runTest {
        val dao = FakeFavoriteMediaDao()
        dao.rows.value = listOf(FavoriteMediaEntity(1, "ANIME", 10L, null, null, 11L))
        val repository = repository(dao, FakeFavoriteMediaRemote())

        assertEquals(listOf(1), repository.getMissingMetadata().map { it.id })
        repository.updateMetadata(1, MediaType.ANIME, "Title", "cover")

        assertEquals("Title", dao.rows.value.single().title)
        assertEquals(1, repository.pendingCount())
        assertTrue(repository.getMissingMetadata().isEmpty())
    }

    private class FakeFavoriteMediaRemote : FavoriteMediaRemoteDataSource {
        val store = mutableMapOf<Pair<Int, String>, FavoriteMediaDto>()
        var failSaves = false
        var failGetAll = false
        var calls = 0

        override suspend fun save(uid: String, favorite: FavoriteMediaDto): Result<Unit> {
            calls++
            if (failSaves) return Result.Failure(Exception("offline"))
            store[favorite.mediaId to favorite.mediaType] = favorite.copy(syncedAt = 100L)
            return Result.Success(Unit)
        }

        override suspend fun delete(uid: String, mediaId: Int, mediaType: String): Result<Unit> {
            calls++
            store.remove(mediaId to mediaType)
            return Result.Success(Unit)
        }

        override suspend fun getAll(uid: String): Result<List<FavoriteMediaDto>> {
            calls++
            if (failGetAll) return Result.Failure(Exception("offline"))
            return Result.Success(store.values.toList())
        }
    }

    private class FakeFavoriteMediaDao : FavoriteMediaDao {
        val rows = MutableStateFlow<List<FavoriteMediaEntity>>(emptyList())

        private fun matches(entity: FavoriteMediaEntity, mediaId: Int, mediaType: String) =
            entity.mediaId == mediaId && entity.mediaType == mediaType

        override suspend fun insert(entity: FavoriteMediaEntity) {
            rows.value = rows.value.filterNot { matches(it, entity.mediaId, entity.mediaType) } + entity
        }

        override suspend fun delete(mediaId: Int, mediaType: String) {
            rows.value = rows.value.filterNot { matches(it, mediaId, mediaType) }
        }

        override fun observeIsFavorite(mediaId: Int, mediaType: String): Flow<Boolean> =
            rows.map { list -> list.any { matches(it, mediaId, mediaType) } }

        override suspend fun isFavorite(mediaId: Int, mediaType: String): Boolean =
            rows.value.any { matches(it, mediaId, mediaType) }

        override suspend fun get(mediaId: Int, mediaType: String): FavoriteMediaEntity? =
            rows.value.firstOrNull { matches(it, mediaId, mediaType) }

        override fun observeAll(mediaType: String): Flow<List<FavoriteMediaEntity>> =
            rows.map { list -> list.filter { it.mediaType == mediaType }.sortedByDescending { it.addedAt } }

        override suspend fun getAll(): List<FavoriteMediaEntity> = rows.value

        override suspend fun getUnsynced(): List<FavoriteMediaEntity> = rows.value.filter { it.syncedAt == null }

        override suspend fun countUnsynced(): Int = rows.value.count { it.syncedAt == null }

        override suspend fun markSynced(mediaId: Int, mediaType: String, addedAt: Long, syncedAt: Long) {
            rows.value = rows.value.map {
                if (matches(it, mediaId, mediaType) && it.addedAt == addedAt) it.copy(syncedAt = syncedAt) else it
            }
        }

        override suspend fun getMissingMetadata(): List<FavoriteMediaEntity> = rows.value.filter { it.title == null }

        override suspend fun updateMetadata(mediaId: Int, mediaType: String, title: String, coverImageUrl: String?) {
            rows.value = rows.value.map {
                if (matches(it, mediaId, mediaType)) it.copy(title = title, coverImageUrl = coverImageUrl, syncedAt = null) else it
            }
        }
    }

    private companion object {
        const val UID = "user-1"
    }
}
