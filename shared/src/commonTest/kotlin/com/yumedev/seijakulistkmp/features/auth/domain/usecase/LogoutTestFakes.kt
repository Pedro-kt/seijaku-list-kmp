package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthProvider
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthUser
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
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
    var signOutResult: Result<Unit> = Result.Success(Unit)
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
}

internal class FakeUserSessionDataRepository(
    private val log: CallLog,
    var pendingAfterUpload: Int = 0,
    var wipePending: Boolean = false,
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

    override fun isWipePending(): Boolean = wipePending

    override fun setWipePending(pending: Boolean) {
        log.calls += "wipePending=$pending"
        wipePending = pending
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
