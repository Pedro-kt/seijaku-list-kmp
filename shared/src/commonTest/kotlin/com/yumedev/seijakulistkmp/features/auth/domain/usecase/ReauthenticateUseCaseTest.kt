package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthProvider
import com.yumedev.seijakulistkmp.features.auth.domain.model.ReauthMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReauthenticateUseCaseTest {

    private val log = CallLog()
    private val authRepository = FakeLogoutAuthRepository(log)
    private val useCase = ReauthenticateUseCase(authRepository)

    @Test
    fun `email account requires password`() = runTest {
        assertEquals(ReauthMethod.PASSWORD, useCase.requiredMethod())
    }

    @Test
    fun `account with google provider requires google`() = runTest {
        authRepository.currentUser = testUser.copy(
            providers = listOf(AuthProvider.EMAIL_PASSWORD, AuthProvider.GOOGLE)
        )

        assertEquals(ReauthMethod.GOOGLE, useCase.requiredMethod())
    }

    @Test
    fun `no user has no reauthentication method`() = runTest {
        authRepository.currentUser = null

        assertNull(useCase.requiredMethod())
    }

    @Test
    fun `blank password fails without calling the repository`() = runTest {
        val result = useCase.withPassword("  ")

        assertIs<AuthError.WrongPassword>((result as Result.Failure).exception)
        assertTrue(log.calls.isEmpty())
    }

    @Test
    fun `wrong password error is returned`() = runTest {
        authRepository.reauthResult = Result.Failure(AuthError.WrongPassword())

        val result = useCase.withPassword("secret")

        assertIs<AuthError.WrongPassword>((result as Result.Failure).exception)
        assertEquals(listOf("reauthPassword"), log.calls)
    }

    @Test
    fun `google mismatch error is returned`() = runTest {
        authRepository.reauthResult = Result.Failure(AuthError.UserMismatch())

        val result = useCase.withGoogle(null)

        assertIs<AuthError.UserMismatch>((result as Result.Failure).exception)
        assertEquals(listOf("reauthGoogle"), log.calls)
    }
}
