package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CompletePendingLogoutCleanupUseCaseTest {

    private val log = CallLog()
    private val authRepository = FakeLogoutAuthRepository(log, currentUser = null)
    private val sessionRepository = FakeUserSessionDataRepository(log)
    private val useCase = CompletePendingLogoutCleanupUseCase(authRepository, sessionRepository)

    @Test
    fun `does nothing when no wipe is pending`() = runTest {
        useCase()

        assertTrue(log.calls.isEmpty())
    }

    @Test
    fun `clears data and resets flag when wipe is pending and no user is signed in`() = runTest {
        sessionRepository.wipePendingFlag = true

        useCase()

        assertEquals(listOf("clear", "wipePending=false"), log.calls)
        assertTrue(sessionRepository.cleared)
        assertFalse(sessionRepository.wipePendingFlag)
    }

    @Test
    fun `keeps data and resets flag when wipe is pending but user is still signed in`() = runTest {
        sessionRepository.wipePendingFlag = true
        authRepository.currentUser = testUser

        useCase()

        assertEquals(listOf("wipePending=false"), log.calls)
        assertFalse(sessionRepository.cleared)
    }
}
