package com.yumedev.seijakulistkmp.features.schedule.data

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.schedule.FakeMediaNextAiringDao
import com.yumedev.seijakulistkmp.features.schedule.FakeNextAiringRemoteDataSource
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.MediaNextAiringEntity
import com.yumedev.seijakulistkmp.features.schedule.data.repository.NextAiringRepositoryImpl
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.tracking.data.remote.RemoteNextAiring
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NextAiringRepositoryImplTest {

    private var now = 1_000_000L
    private val hour = 3_600L
    private val dao = FakeMediaNextAiringDao()
    private val remote = FakeNextAiringRemoteDataSource()
    private val repository = NextAiringRepositoryImpl(dao, remote) { now }

    @Test
    fun `missing rows are fetched and stored, including anime without next episode`() = runTest {
        remote.response = listOf(RemoteNextAiring(1, 8, now + 2 * hour))

        val result = repository.refresh(setOf(1, 2), force = false)

        assertEquals(Result.Success(Unit), result)
        assertEquals(1, remote.requests.size)
        assertEquals(setOf(1, 2), dao.rows.value.keys)
        assertEquals(mapOf(1 to NextAiring(1, 8, now + 2 * hour)), repository.observeNextAiring().first())
    }

    @Test
    fun `fresh data does not hit the network`() = runTest {
        dao.rows.value = mapOf(1 to MediaNextAiringEntity(1, 8, now + 5 * hour, fetchedAt = now - hour))

        repository.refresh(setOf(1), force = false)

        assertTrue(remote.requests.isEmpty())
    }

    @Test
    fun `data older than three hours is refreshed`() = runTest {
        dao.rows.value = mapOf(1 to MediaNextAiringEntity(1, 8, now + 5 * hour, fetchedAt = now - 3 * hour))
        remote.response = listOf(RemoteNextAiring(1, 8, now + 6 * hour))

        repository.refresh(setOf(1), force = false)

        assertEquals(1, remote.requests.size)
        assertEquals(now + 6 * hour, dao.rows.value.getValue(1).nextAiringAt)
    }

    @Test
    fun `an episode that already aired triggers a refresh`() = runTest {
        dao.rows.value = mapOf(1 to MediaNextAiringEntity(1, 8, now - 10, fetchedAt = now - 60))
        remote.response = listOf(RemoteNextAiring(1, 9, now + 7 * 24 * hour))

        repository.refresh(setOf(1), force = false)

        assertEquals(9, dao.rows.value.getValue(1).nextEpisode)
    }

    @Test
    fun `force always hits the network`() = runTest {
        dao.rows.value = mapOf(1 to MediaNextAiringEntity(1, 8, now + 5 * hour, fetchedAt = now))

        repository.refresh(setOf(1), force = true)

        assertEquals(1, remote.requests.size)
    }

    @Test
    fun `anime no longer watched are removed`() = runTest {
        dao.rows.value = mapOf(
            1 to MediaNextAiringEntity(1, 8, now + hour, fetchedAt = now),
            2 to MediaNextAiringEntity(2, 3, now + hour, fetchedAt = now)
        )

        repository.refresh(setOf(1), force = false)

        assertEquals(setOf(1), dao.rows.value.keys)
    }

    @Test
    fun `empty watching list clears everything`() = runTest {
        dao.rows.value = mapOf(1 to MediaNextAiringEntity(1, 8, now + hour, fetchedAt = now))

        repository.refresh(emptySet(), force = false)

        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `network failure keeps stored data and returns failure`() = runTest {
        val stored = MediaNextAiringEntity(1, 8, now + hour, fetchedAt = now - 4 * hour)
        dao.rows.value = mapOf(1 to stored)
        remote.error = IllegalStateException("offline")

        val result = repository.refresh(setOf(1), force = false)

        assertIs<Result.Failure>(result)
        assertEquals(stored, dao.rows.value.getValue(1))
    }
}
