package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DeleteAccountUseCaseTest {

    private val log = CallLog()
    private val authRepository = FakeLogoutAuthRepository(log)
    private val sessionRepository = FakeUserSessionDataRepository(log)
    private val accountRepository = FakeAccountDeletionRepository(log)
    private val restorer = FakeCloudUserDataRestorer(log)
    private val useCase = DeleteAccountUseCase(
        authRepository = authRepository,
        sessionDataRepository = sessionRepository,
        accountDeletionRepository = accountRepository,
        notificationScheduler = FakeAiringNotificationScheduler(log),
        cloudDataRestorer = restorer
    )

    @Test
    fun `successful deletion removes remote data before the user and then clears the device`() = runTest {
        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertEquals(
            listOf(
                "wipePending=true",
                "residualPending=true",
                "syncPaused",
                "deleteRemote",
                "deleteUser",
                "cancelAlarms",
                "clear",
                "wipePending=false",
                "syncPaused",
                "clearResidual",
                "residualPending=false"
            ),
            log.calls
        )
        assertTrue(sessionRepository.cleared)
        assertTrue(accountRepository.residualCleared)
        assertFalse(sessionRepository.wipePendingFlag)
        assertFalse(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `remote deletion failure keeps the account and local data and restores the cloud copy`() = runTest {
        accountRepository.remoteResult = Result.Failure(AuthError.NetworkError())

        val result = useCase()

        assertIs<Result.Failure>(result)
        assertFalse("deleteUser" in log.calls)
        assertFalse("clear" in log.calls)
        assertFalse("cancelAlarms" in log.calls)
        assertTrue("restore" in log.calls)
        assertFalse(sessionRepository.wipePendingFlag)
        assertFalse(accountRepository.residualWipePendingFlag)
        assertTrue(authRepository.currentUser != null)
    }

    @Test
    fun `remote deletion that exceeds the timeout fails without deleting the user`() = runTest {
        accountRepository.remoteDelayMillis = 120_000

        val result = useCase()

        assertIs<AuthError.Timeout>((result as Result.Failure).exception)
        assertFalse("deleteUser" in log.calls)
        assertTrue("restore" in log.calls)
        assertFalse(sessionRepository.wipePendingFlag)
        assertFalse(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `recent login required keeps local data and restores the cloud copy`() = runTest {
        authRepository.deleteUserResult = Result.Failure(AuthError.RequiresRecentLogin())

        val result = useCase()

        assertIs<AuthError.RequiresRecentLogin>((result as Result.Failure).exception)
        assertFalse("clear" in log.calls)
        assertTrue("restore" in log.calls)
        assertFalse(sessionRepository.wipePendingFlag)
        assertFalse(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `failed restore keeps the residual flag so the next start retries it`() = runTest {
        accountRepository.remoteResult = Result.Failure(AuthError.NetworkError())
        restorer.restoreResult = false

        val result = useCase()

        assertIs<Result.Failure>(result)
        assertFalse(sessionRepository.wipePendingFlag)
        assertTrue(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `local cleanup failure after deleting the user keeps the wipe flag for the next start`() = runTest {
        sessionRepository.clearError = IllegalStateException("db")

        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertTrue(sessionRepository.wipePendingFlag)
        assertTrue(accountRepository.residualCleared)
        assertFalse(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `residual cleanup failure after deleting the user keeps the residual flag`() = runTest {
        accountRepository.residualClearError = IllegalStateException("io")

        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertTrue(sessionRepository.cleared)
        assertTrue(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `no signed in user fails without touching anything`() = runTest {
        authRepository.currentUser = null

        val result = useCase()

        assertIs<AuthError.NotSignedIn>((result as Result.Failure).exception)
        assertTrue(log.calls.isEmpty())
    }
}
