package com.yumedev.seijakulistkmp.features.auth.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import kotlinx.coroutines.withTimeoutOrNull

class LogoutUseCase(
    private val authRepository: AuthRepository,
    private val syncScheduler: MediaListSyncScheduler
) {
    suspend operator fun invoke(): Result<Unit> {
        withTimeoutOrNull(FLUSH_TIMEOUT_MS) { syncScheduler.flush() }
        return authRepository.signOut()
    }

    private companion object {
        const val FLUSH_TIMEOUT_MS = 5_000L
    }
}
