package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.LogoutResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LogoutUseCaseTest {

    private val log = CallLog()
    private val authRepository = FakeLogoutAuthRepository(log)
    private val sessionRepository = FakeUserSessionDataRepository(log)
    private val useCase = LogoutUseCase(
        authRepository = authRepository,
        sessionDataRepository = sessionRepository,
        notificationScheduler = FakeAiringNotificationScheduler(log)
    )

    @Test
    fun `logout without pending changes cancels alarms then signs out then clears data`() = runTest {
        val result = useCase()

        assertEquals(Result.Success(LogoutResult.Success), result)
        assertEquals(
            listOf("upload", "wipePending=true", "cancelAlarms", "signOut", "clear", "wipePending=false"),
            log.calls
        )
        assertTrue(sessionRepository.cleared)
        assertFalse(sessionRepository.wipePendingFlag)
    }

    @Test
    fun `logout with pending changes returns PendingChanges and keeps session and data`() = runTest {
        sessionRepository.pendingAfterUpload = 3

        val result = useCase()

        assertEquals(Result.Success(LogoutResult.PendingChanges(3)), result)
        assertEquals(listOf("upload"), log.calls)
        assertFalse(sessionRepository.cleared)
        assertEquals(testUser, authRepository.currentUser)
    }

    @Test
    fun `forced logout with pending changes skips upload and clears data`() = runTest {
        sessionRepository.pendingAfterUpload = 3

        val result = useCase(force = true)

        assertEquals(Result.Success(LogoutResult.Success), result)
        assertFalse("upload" in log.calls)
        assertTrue(sessionRepository.cleared)
    }

    @Test
    fun `sign out failure keeps local data and resets wipe flag`() = runTest {
        val error = AuthError.Unknown()
        authRepository.signOutResult = Result.Failure(error)

        val result = useCase()

        assertEquals(Result.Failure(error), result)
        assertFalse("clear" in log.calls)
        assertFalse(sessionRepository.cleared)
        assertFalse(sessionRepository.wipePendingFlag)
    }

    @Test
    fun `clear failure after sign out keeps wipe flag for retry on next launch`() = runTest {
        val error = IllegalStateException("db error")
        sessionRepository.clearError = error

        val result = useCase()

        assertEquals(Result.Failure(error), result)
        assertTrue(sessionRepository.wipePendingFlag)
    }
}
