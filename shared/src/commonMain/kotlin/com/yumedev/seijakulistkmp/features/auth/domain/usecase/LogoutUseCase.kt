package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.model.LogoutResult
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class LogoutUseCase(
    private val authRepository: AuthRepository,
    private val sessionDataRepository: UserSessionDataRepository,
    private val notificationScheduler: AiringNotificationScheduler
) {
    suspend operator fun invoke(force: Boolean = false): Result<LogoutResult> {
        if (!force) {
            val pendingChanges = sessionDataRepository.uploadPendingChanges()
            if (pendingChanges > 0) {
                return Result.Success(LogoutResult.PendingChanges(pendingChanges))
            }
        }

        sessionDataRepository.setWipePending(true)
        notificationScheduler.cancelScheduledEpisodeAlarms()

        val signOutResult = authRepository.signOut()
        if (signOutResult is Result.Failure) {
            sessionDataRepository.setWipePending(false)
            return signOutResult
        }

        return withContext(NonCancellable) {
            try {
                sessionDataRepository.clearLocalUserData()
                sessionDataRepository.setWipePending(false)
                Result.Success(LogoutResult.Success)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }
}
