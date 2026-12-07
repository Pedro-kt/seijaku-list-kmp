package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthProvider
import com.yumedev.seijakulistkmp.features.auth.domain.model.ReauthMethod
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository

class ReauthenticateUseCase(
    private val authRepository: AuthRepository
) {
    suspend fun requiredMethod(): ReauthMethod? {
        val user = authRepository.getCurrentUserSync() ?: return null
        return when {
            AuthProvider.GOOGLE in user.providers -> ReauthMethod.GOOGLE
            AuthProvider.EMAIL_PASSWORD in user.providers -> ReauthMethod.PASSWORD
            else -> null
        }
    }

    suspend fun withPassword(password: String): Result<Unit> {
        if (password.isBlank()) {
            return Result.Failure(AuthError.WrongPassword())
        }
        return authRepository.reauthenticateWithPassword(password)
    }

    suspend fun withGoogle(activityContext: Any?): Result<Unit> =
        authRepository.reauthenticateWithGoogle(activityContext)
}
