package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.features.detail.data.local.MediaDetailLocalDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.MediaDetailRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.data.repository.MediaDetailRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class MediaDetailRepositoryImplTest {

    private val remoteDetail = MediaDetail(id = 1, type = MediaType.ANIME, title = "Remote")
    private val storedDetail = MediaDetail(id = 1, type = MediaType.ANIME, title = "Stored")
    private val listDetail = MediaDetail(id = 1, type = MediaType.ANIME, title = "From list", isInList = true)

    @Test
    fun emitsCachedThenFreshAndStoresFresh() = runTest {
        val local = FakeLocal(stored = storedDetail)
        val repository = MediaDetailRepositoryImpl(FakeRemote(result = remoteDetail), local)

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(listOf(DetailLoad.Cached(storedDetail), DetailLoad.Fresh(remoteDetail)), emissions)
        assertEquals(listOf(remoteDetail), local.saved)
    }

    @Test
    fun emitsOnlyFreshWithoutStoredData() = runTest {
        val repository = MediaDetailRepositoryImpl(FakeRemote(result = remoteDetail), FakeLocal())

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(listOf<DetailLoad>(DetailLoad.Fresh(remoteDetail)), emissions)
    }

    @Test
    fun failureAfterCachedKeepsData() = runTest {
        val error = IllegalStateException("offline")
        val repository = MediaDetailRepositoryImpl(FakeRemote(error = error), FakeLocal(stored = storedDetail))

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(DetailLoad.Cached(storedDetail), emissions[0])
        val failed = assertIs<DetailLoad.Failed>(emissions[1])
        assertTrue(failed.hasData)
        assertEquals(error, failed.error)
    }

    @Test
    fun fallsBackToListEntryWhenNothingStored() = runTest {
        val repository = MediaDetailRepositoryImpl(
            FakeRemote(error = IllegalStateException("offline")),
            FakeLocal(fromList = listDetail)
        )

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(DetailLoad.Cached(listDetail), emissions[0])
        assertTrue(assertIs<DetailLoad.Failed>(emissions[1]).hasData)
    }

    @Test
    fun failureWithoutAnyDataReportsNoData() = runTest {
        val repository = MediaDetailRepositoryImpl(FakeRemote(error = IllegalStateException("offline")), FakeLocal())

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(1, emissions.size)
        assertEquals(false, assertIs<DetailLoad.Failed>(emissions[0]).hasData)
    }

    @Test
    fun brokenLocalStorageDoesNotBlockNetwork() = runTest {
        val repository = MediaDetailRepositoryImpl(FakeRemote(result = remoteDetail), FakeLocal(failing = true))

        val emissions = repository.observeDetail(1, MediaType.ANIME).toList()

        assertEquals(listOf<DetailLoad>(DetailLoad.Fresh(remoteDetail)), emissions)
    }

    private class FakeRemote(
        private val result: MediaDetail? = null,
        private val error: Exception? = null
    ) : MediaDetailRemoteDataSource {
        override suspend fun fetch(id: Int, type: MediaType): MediaDetail {
            error?.let { throw it }
            return result!!
        }
    }

    private class FakeLocal(
        private val stored: MediaDetail? = null,
        private val fromList: MediaDetail? = null,
        private val failing: Boolean = false
    ) : MediaDetailLocalDataSource {
        val saved = mutableListOf<MediaDetail>()

        override suspend fun get(id: Int, type: MediaType): MediaDetail? {
            if (failing) throw IllegalStateException("db")
            return stored
        }

        override suspend fun save(detail: MediaDetail) {
            if (failing) throw IllegalStateException("db")
            saved.add(detail)
        }

        override suspend fun fromListEntry(id: Int, type: MediaType): MediaDetail? {
            if (failing) throw IllegalStateException("db")
            return fromList
        }
    }
}
