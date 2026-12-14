package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DetailLoadControllerTest {

    private val cached = MediaDetail(id = 1, type = MediaType.ANIME, title = "Cached")
    private val fresh = MediaDetail(id = 1, type = MediaType.ANIME, title = "Fresh")
    private val offline = IllegalStateException("offline")

    @Test
    fun freshReplacesCachedAndStopsLoading() = runTest {
        val source = FakeSource { flow { emit(DetailLoad.Cached(cached)); emit(DetailLoad.Fresh(fresh)) } }
        val controller = DetailLoadController(backgroundScope, source::observe, MutableStateFlow(true))

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()

        val state = controller.state.value
        assertEquals(fresh, state.detail)
        assertFalse(state.isLoading)
        assertFalse(state.isStale)
        assertNull(state.error)
    }

    @Test
    fun failedRefreshKeepsContentAndMarksStale() = runTest {
        val source = FakeSource {
            flow { emit(DetailLoad.Cached(cached)); emit(DetailLoad.Failed(offline, hasData = true)) }
        }
        val controller = DetailLoadController(backgroundScope, source::observe, MutableStateFlow(false))

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()

        val state = controller.state.value
        assertEquals(cached, state.detail)
        assertTrue(state.isStale)
        assertNull(state.error)
    }

    @Test
    fun failureWithoutDataShowsError() = runTest {
        val source = FakeSource { flow { emit(DetailLoad.Failed(offline, hasData = false)) } }
        val controller = DetailLoadController(backgroundScope, source::observe, MutableStateFlow(false))

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()

        assertEquals(offline, controller.state.value.error)
        assertNull(controller.state.value.detail)
    }

    @Test
    fun loadingTheSameMediaTwiceDoesNotReload() = runTest {
        val source = FakeSource { flow { emit(DetailLoad.Fresh(fresh)) } }
        val controller = DetailLoadController(backgroundScope, source::observe, MutableStateFlow(true))

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()
        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()

        assertEquals(1, source.calls)
    }

    @Test
    fun reconnectingRetriesStaleContent() = runTest {
        var attempt = 0
        val source = FakeSource {
            attempt++
            if (attempt == 1) {
                flow { emit(DetailLoad.Cached(cached)); emit(DetailLoad.Failed(offline, hasData = true)) }
            } else {
                flow { emit(DetailLoad.Cached(cached)); emit(DetailLoad.Fresh(fresh)) }
            }
        }
        val online = MutableStateFlow(false)
        val controller = DetailLoadController(backgroundScope, source::observe, online)

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()
        assertTrue(controller.state.value.isStale)

        online.value = true
        advanceUntilIdle()

        assertEquals(2, source.calls)
        assertEquals(fresh, controller.state.value.detail)
        assertFalse(controller.state.value.isStale)
    }

    @Test
    fun reconnectingDoesNotReloadFreshContent() = runTest {
        val source = FakeSource { flow { emit(DetailLoad.Fresh(fresh)) } }
        val online = MutableStateFlow(false)
        val controller = DetailLoadController(backgroundScope, source::observe, online)

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()
        online.value = true
        advanceUntilIdle()

        assertEquals(1, source.calls)
    }

    @Test
    fun manualRetryAfterErrorLoadsAgain() = runTest {
        var attempt = 0
        val source = FakeSource {
            attempt++
            if (attempt == 1) flow { emit(DetailLoad.Failed(offline, hasData = false)) }
            else flow { emit(DetailLoad.Fresh(fresh)) }
        }
        val controller = DetailLoadController(backgroundScope, source::observe, MutableStateFlow(true))

        controller.load(1, MediaType.ANIME)
        advanceUntilIdle()
        controller.retry()
        advanceUntilIdle()

        assertEquals(fresh, controller.state.value.detail)
        assertNull(controller.state.value.error)
    }

    private class FakeSource(private val next: () -> Flow<DetailLoad>) {
        var calls = 0
            private set

        fun observe(id: Int, type: MediaType): Flow<DetailLoad> {
            calls++
            return next()
        }
    }
}
