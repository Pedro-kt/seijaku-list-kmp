package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CompletePendingAccountCleanupUseCaseTest {

    private val log = CallLog()
    private val authRepository = FakeLogoutAuthRepository(log, currentUser = null)
    private val accountRepository = FakeAccountDeletionRepository(log)
    private val restorer = FakeCloudUserDataRestorer(log)
    private val useCase = CompletePendingAccountCleanupUseCase(
        authRepository = authRepository,
        sessionDataRepository = FakeUserSessionDataRepository(log),
        accountDeletionRepository = accountRepository,
        notificationScheduler = FakeAiringNotificationScheduler(log),
        cloudDataRestorer = restorer,
        analyticsManager = FakeAnalyticsManager(log)
    )

    @Test
    fun `without pending flag nothing happens`() = runTest {
        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertTrue(log.calls.isEmpty())
    }

    @Test
    fun `pending flag without user cancels alarms, unlinks analytics and clears residual data`() = runTest {
        accountRepository.residualWipePendingFlag = true

        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertEquals(
            listOf(
                "cancelAlarms",
                "analyticsUserId=null",
                "syncPaused",
                "clearResidual",
                "residualPending=false"
            ),
            log.calls
        )
        assertTrue(accountRepository.residualCleared)
    }

    @Test
    fun `pending flag with a signed in user restores the cloud copy and resets the flag`() = runTest {
        accountRepository.residualWipePendingFlag = true
        authRepository.currentUser = testUser

        useCase()

        assertEquals(listOf("restore", "residualPending=false"), log.calls)
        assertFalse(accountRepository.residualCleared)
    }

    @Test
    fun `failed restore keeps the flag for the next start`() = runTest {
        accountRepository.residualWipePendingFlag = true
        authRepository.currentUser = testUser
        restorer.restoreResult = false

        useCase()

        assertTrue(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `cleanup failure keeps the flag for the next start`() = runTest {
        accountRepository.residualWipePendingFlag = true
        accountRepository.residualClearError = IllegalStateException("io")

        val result = useCase()

        assertIs<Result.Failure>(result)
        assertTrue(accountRepository.residualWipePendingFlag)
    }

    @Test
    fun `restore that never answers times out and keeps the flag`() = runTest {
        accountRepository.residualWipePendingFlag = true
        authRepository.currentUser = testUser
        restorer.hangForever = true

        val result = useCase()

        assertEquals(Result.Success(Unit), result)
        assertTrue(accountRepository.residualWipePendingFlag)
    }
}
