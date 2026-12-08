package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AccountDeletionRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.CloudUserDataRestorer
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class CompletePendingAccountCleanupUseCase(
    private val authRepository: AuthRepository,
    private val sessionDataRepository: UserSessionDataRepository,
    private val accountDeletionRepository: AccountDeletionRepository,
    private val notificationScheduler: AiringNotificationScheduler,
    private val cloudDataRestorer: CloudUserDataRestorer,
    private val analyticsManager: AnalyticsManager
) {
    suspend operator fun invoke(): Result<Unit> {
        if (!accountDeletionRepository.isResidualWipePending()) {
            return Result.Success(Unit)
        }

        val accountStillExists = authRepository.getCurrentUserSync() != null

        return withContext(NonCancellable) {
            try {
                if (accountStillExists) {
                    val restored = withTimeoutOrNull(RESTORE_TIMEOUT_MS) { cloudDataRestorer.restore() } == true
                    if (restored) {
                        accountDeletionRepository.setResidualWipePending(false)
                    }
                } else {
                    clearDeletedAccountLeftovers()
                    accountDeletionRepository.setResidualWipePending(false)
                }
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.Failure(e)
            }
        }
    }

    private suspend fun clearDeletedAccountLeftovers() {
        try {
            notificationScheduler.cancelScheduledEpisodeAlarms()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Unit
        }
        analyticsManager.setUserId(null)
        sessionDataRepository.withSyncPaused {
            accountDeletionRepository.clearDeviceResidualData()
        }
    }

    private companion object {
        const val RESTORE_TIMEOUT_MS = 60_000L
    }
}
