package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthProvider
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthUser
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AccountDeletionRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.CloudUserDataRestorer
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class CallLog {
    val calls = mutableListOf<String>()
}

internal val testUser = AuthUser(
    uid = "uid-a",
    email = "a@test.com",
    displayName = "A",
    photoUrl = null,
    isEmailVerified = true,
    isAnonymous = false,
    providers = listOf(AuthProvider.EMAIL_PASSWORD)
)

internal class FakeLogoutAuthRepository(
    private val log: CallLog,
    var currentUser: AuthUser? = testUser,
    var signOutResult: Result<Unit> = Result.Success(Unit),
    var reauthResult: Result<Unit> = Result.Success(Unit),
    var deleteUserResult: Result<Unit> = Result.Success(Unit)
) : AuthRepository {
    override suspend fun signInWithEmail(email: String, password: String): Result<AuthUser> =
        Result.Failure(AuthError.Unknown())

    override suspend fun signUpWithEmail(email: String, password: String): Result<AuthUser> =
        Result.Failure(AuthError.Unknown())

    override suspend fun signInWithGoogle(activityContext: Any?): Result<AuthUser> =
        Result.Failure(AuthError.Unknown())

    override suspend fun signOut(): Result<Unit> {
        log.calls += "signOut"
        if (signOutResult is Result.Success) currentUser = null
        return signOutResult
    }

    override fun getCurrentUser(): Flow<AuthUser?> = flowOf(currentUser)

    override suspend fun getCurrentUserSync(): AuthUser? = currentUser

    override fun isAuthenticated(): Flow<Boolean> = flowOf(currentUser != null)

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = Result.Success(Unit)

    override suspend fun sendEmailVerification(): Result<Unit> = Result.Success(Unit)

    override suspend fun reauthenticateWithPassword(password: String): Result<Unit> {
        log.calls += "reauthPassword"
        return reauthResult
    }

    override suspend fun reauthenticateWithGoogle(activityContext: Any?): Result<Unit> {
        log.calls += "reauthGoogle"
        return reauthResult
    }

    override suspend fun deleteCurrentUser(): Result<Unit> {
        log.calls += "deleteUser"
        if (deleteUserResult is Result.Success) currentUser = null
        return deleteUserResult
    }
}

internal class FakeUserSessionDataRepository(
    private val log: CallLog,
    var pendingAfterUpload: Int = 0,
    var wipePendingFlag: Boolean = false,
    var clearError: Exception? = null
) : UserSessionDataRepository {
    var cleared = false

    override suspend fun uploadPendingChanges(): Int {
        log.calls += "upload"
        return pendingAfterUpload
    }

    override suspend fun clearLocalUserData() {
        log.calls += "clear"
        clearError?.let { throw it }
        cleared = true
    }

    override suspend fun <T> withSyncPaused(block: suspend () -> T): T {
        log.calls += "syncPaused"
        return block()
    }

    override fun isWipePending(): Boolean = wipePendingFlag

    override fun setWipePending(pending: Boolean) {
        log.calls += "wipePending=$pending"
        wipePendingFlag = pending
    }
}

internal class FakeAiringNotificationScheduler(
    private val log: CallLog
) : AiringNotificationScheduler {
    override fun startPeriodicSync() = Unit

    override fun cancelAll() = Unit

    override suspend fun cancelScheduledEpisodeAlarms() {
        log.calls += "cancelAlarms"
    }
}

internal class FakeAccountDeletionRepository(
    private val log: CallLog,
    var remoteResult: Result<Unit> = Result.Success(Unit),
    var remoteDelayMillis: Long = 0,
    var residualWipePendingFlag: Boolean = false,
    var residualClearError: Exception? = null
) : AccountDeletionRepository {
    var residualCleared = false

    override suspend fun deleteRemoteUserData(uid: String): Result<Unit> {
        log.calls += "deleteRemote"
        if (remoteDelayMillis > 0) kotlinx.coroutines.delay(remoteDelayMillis)
        return remoteResult
    }

    override suspend fun clearDeviceResidualData() {
        log.calls += "clearResidual"
        residualClearError?.let { throw it }
        residualCleared = true
    }

    override fun isResidualWipePending(): Boolean = residualWipePendingFlag

    override fun setResidualWipePending(pending: Boolean) {
        log.calls += "residualPending=$pending"
        residualWipePendingFlag = pending
    }
}

internal class FakeCloudUserDataRestorer(
    private val log: CallLog,
    var restoreResult: Boolean = true,
    var hangForever: Boolean = false
) : CloudUserDataRestorer {
    override suspend fun restore(): Boolean {
        log.calls += "restore"
        if (hangForever) awaitCancellation()
        return restoreResult
    }
}

internal class FakeAnalyticsManager(
    private val log: CallLog
) : AnalyticsManager {
    override fun logEvent(eventName: String, params: Map<String, Any>) = Unit

    override fun setUserProperty(name: String, value: String) = Unit

    override fun setUserId(userId: String?) {
        log.calls += "analyticsUserId=$userId"
    }

    override fun logScreenView(screenName: String, screenClass: String) = Unit

    override fun logError(throwable: Throwable, context: Map<String, String>) = Unit

    override fun setCustomKey(key: String, value: String) = Unit

    override fun setCustomKey(key: String, value: Boolean) = Unit

    override fun setCustomKey(key: String, value: Int) = Unit
}
