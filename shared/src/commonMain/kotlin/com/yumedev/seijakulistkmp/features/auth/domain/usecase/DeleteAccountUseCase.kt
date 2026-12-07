package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AccountDeletionRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.CloudUserDataRestorer
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class DeleteAccountUseCase(
    private val authRepository: AuthRepository,
    private val sessionDataRepository: UserSessionDataRepository,
    private val accountDeletionRepository: AccountDeletionRepository,
    private val notificationScheduler: AiringNotificationScheduler,
    private val cloudDataRestorer: CloudUserDataRestorer,
    private val remoteTimeoutMillis: Long = REMOTE_TIMEOUT_MS,
    private val restoreTimeoutMillis: Long = RESTORE_TIMEOUT_MS
) {
    suspend operator fun invoke(): Result<Unit> {
        val user = authRepository.getCurrentUserSync()
            ?: return Result.Failure(AuthError.NotSignedIn())

        return withContext(NonCancellable) {
            sessionDataRepository.setWipePending(true)
            accountDeletionRepository.setResidualWipePending(true)

            val remoteResult = sessionDataRepository.withSyncPaused {
                deleteRemoteDataAndUser(user.uid)
            }
            if (remoteResult is Result.Failure) {
                sessionDataRepository.setWipePending(false)
                restoreCloudCopy()
                return@withContext remoteResult
            }

            clearLocalData()
            Result.Success(Unit)
        }
    }

    private suspend fun deleteRemoteDataAndUser(uid: String): Result<Unit> {
        val remoteResult = withTimeoutOrNull(remoteTimeoutMillis) {
            accountDeletionRepository.deleteRemoteUserData(uid)
        } ?: return Result.Failure(AuthError.Timeout())

        if (remoteResult is Result.Failure) {
            return remoteResult
        }
        return authRepository.deleteCurrentUser()
    }

    private suspend fun restoreCloudCopy() {
        val restored = try {
            withTimeoutOrNull(restoreTimeoutMillis) { cloudDataRestorer.restore() } ?: false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
        if (restored) {
            accountDeletionRepository.setResidualWipePending(false)
        }
    }

    private suspend fun clearLocalData() {
        attempt { notificationScheduler.cancelScheduledEpisodeAlarms() }
        attempt {
            sessionDataRepository.clearLocalUserData()
            sessionDataRepository.setWipePending(false)
        }
        attempt {
            sessionDataRepository.withSyncPaused {
                accountDeletionRepository.clearDeviceResidualData()
            }
            accountDeletionRepository.setResidualWipePending(false)
        }
    }

    private suspend fun attempt(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private companion object {
        const val REMOTE_TIMEOUT_MS = 60_000L
        const val RESTORE_TIMEOUT_MS = 30_000L
    }
}
