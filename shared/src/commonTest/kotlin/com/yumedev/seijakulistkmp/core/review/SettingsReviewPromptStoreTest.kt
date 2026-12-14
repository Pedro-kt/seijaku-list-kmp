package com.yumedev.seijakulistkmp.core.review

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettingsReviewPromptStoreTest {

    private val settings = FakeSettings()

    @Test
    fun firstLaunchIsKeptAcrossLaunches() {
        SettingsReviewPromptStore(settings).recordLaunch(100)
        SettingsReviewPromptStore(settings).recordLaunch(200)

        val state = SettingsReviewPromptStore(settings).read()
        assertEquals(100, state.firstLaunchMillis)
        assertEquals(2, state.launchCount)
        assertNull(state.lastPromptMillis)
    }

    @Test
    fun aLaunchIsCountedOncePerProcess() {
        val store = SettingsReviewPromptStore(settings)

        store.recordLaunch(100)
        store.recordLaunch(150)

        assertEquals(1, store.read().launchCount)
    }

    @Test
    fun markPromptedStoresTheDate() {
        val store = SettingsReviewPromptStore(settings)

        store.markPrompted(500)

        assertEquals(500, store.read().lastPromptMillis)
    }
}
