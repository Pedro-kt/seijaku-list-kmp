package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class CompletePendingLogoutCleanupUseCase(
    private val authRepository: AuthRepository,
    private val sessionDataRepository: UserSessionDataRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        if (!sessionDataRepository.isWipePending()) {
            return Result.Success(Unit)
        }

        if (authRepository.getCurrentUserSync() != null) {
            sessionDataRepository.setWipePending(false)
            return Result.Success(Unit)
        }

        return withContext(NonCancellable) {
            try {
                sessionDataRepository.clearLocalUserData()
                sessionDataRepository.setWipePending(false)
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }
}
