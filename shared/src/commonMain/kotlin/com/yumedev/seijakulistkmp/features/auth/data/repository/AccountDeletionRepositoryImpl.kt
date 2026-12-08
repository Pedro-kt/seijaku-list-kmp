package com.yumedev.seijakulistkmp.features.auth.data.repository

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.cleanup.DeviceUserDataCleaner
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.sync.CloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.features.auth.data.remote.UserRemoteDataDeletionDataSource
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AccountDeletionRepository
import com.yumedev.seijakulistkmp.features.search.domain.repository.RecentSearchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

class AccountDeletionRepositoryImpl(
    private val remoteDataSource: UserRemoteDataDeletionDataSource,
    private val recentSearchRepository: RecentSearchRepository,
    private val deviceUserDataCleaner: DeviceUserDataCleaner,
    private val cloudPendingWritesMonitor: CloudPendingWritesMonitor,
    private val settings: Settings
) : AccountDeletionRepository {

    override suspend fun deleteRemoteUserData(uid: String): Result<Unit> {
        return try {
            awaitCloudPendingWrites()
            remoteDataSource.deleteAllUserData(uid)
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(AuthError.Unknown(e.message ?: "Failed to delete remote user data"))
        }
    }

    override suspend fun clearDeviceResidualData() {
        recentSearchRepository.clearAllRecentSearches()
        deviceUserDataCleaner.clear()
    }

    override fun isResidualWipePending(): Boolean =
        settings.getBoolean(KEY_PENDING_ACCOUNT_RESIDUAL_WIPE, false)

    override fun setResidualWipePending(pending: Boolean) {
        settings.putBoolean(KEY_PENDING_ACCOUNT_RESIDUAL_WIPE, pending)
    }

    private suspend fun awaitCloudPendingWrites() {
        try {
            withTimeoutOrNull(PENDING_WRITES_TIMEOUT_MS) {
                cloudPendingWritesMonitor.awaitPendingWrites()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private companion object {
        const val KEY_PENDING_ACCOUNT_RESIDUAL_WIPE = "pending_account_residual_wipe"
        const val PENDING_WRITES_TIMEOUT_MS = 10_000L
    }
}
