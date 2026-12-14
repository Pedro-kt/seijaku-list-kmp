package com.yumedev.seijakulistkmp.features.settings

import com.yumedev.seijakulistkmp.features.settings.data.repository.SettingsRepositoryImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsRepositoryHapticsTest {

    private val settings = FakeObservableSettings()

    @Test
    fun hapticsAreEnabledOnAFreshInstall() = runTest {
        assertTrue(SettingsRepositoryImpl(settings).getHapticsEnabled().first())
    }

    @Test
    fun disablingHapticsIsKeptAcrossRestarts() = runTest {
        SettingsRepositoryImpl(settings).setHapticsEnabled(false)

        assertFalse(SettingsRepositoryImpl(settings).getHapticsEnabled().first())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun observersReceiveTheNewValue() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val repository = SettingsRepositoryImpl(settings, dispatcher)
        val values = mutableListOf<Boolean>()
        backgroundScope.launch(dispatcher) {
            repository.getHapticsEnabled().toList(values)
        }

        repository.setHapticsEnabled(false)
        repository.setHapticsEnabled(true)

        assertEquals(listOf(true, false, true), values)
    }
}
