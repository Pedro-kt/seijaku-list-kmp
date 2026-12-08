package com.yumedev.seijakulistkmp.features.profile.domain.usecase

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirestoreProfileDataSource
import com.yumedev.seijakulistkmp.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

class UploadPendingProfileInfoUseCase(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val firestoreDataSource: FirestoreProfileDataSource,
    private val settings: Settings
) {
    suspend operator fun invoke() {
        if (settings.getBoolean(KEY_DONE, false)) return
        try {
            if (upload()) settings.putBoolean(KEY_DONE, true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private suspend fun upload(): Boolean {
        val user = authRepository.getCurrentUserSync() ?: return false
        if (user.isAnonymous) return false
        val local = profileRepository.getCurrentProfileSync() ?: return false

        val read = withTimeoutOrNull(NETWORK_TIMEOUT_MS) { firestoreDataSource.getProfile(user.uid) }
        if (read !is Result.Success) return false
        val remote = read.data ?: return true

        val upload = ProfileInfoBackfill.resolveUpload(
            local = ProfileInfoBackfill.ProfileInfo(
                name = local.name,
                about = local.about,
                updatedAt = local.updatedAt.toEpochMilliseconds()
            ),
            remote = ProfileInfoBackfill.ProfileInfo(
                name = remote.name,
                about = remote.about,
                updatedAt = remote.updatedAt
            )
        ) ?: return true

        val updates = mapOf(
            "name" to upload.name,
            "about" to upload.about,
            "updatedAt" to upload.updatedAt
        )
        val write = withTimeoutOrNull(NETWORK_TIMEOUT_MS) { firestoreDataSource.updateProfile(user.uid, updates) }
        return write is Result.Success
    }

    private companion object {
        const val KEY_DONE = "profile_info_backfill_v1"
        const val NETWORK_TIMEOUT_MS = 15_000L
    }
}
