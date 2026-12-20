package com.yumedev.seijakulistkmp.features.auth.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.SyncAchievementsWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.repository.CloudUserDataRestorer
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteEpisodesWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteMediaWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.SyncProfileWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SyncMediaListWithFirestoreUseCase
import kotlinx.coroutines.CancellationException

class CloudUserDataRestorerImpl(
    private val syncProfile: SyncProfileWithFirestoreUseCase,
    private val syncMediaList: SyncMediaListWithFirestoreUseCase,
    private val syncFavoriteEpisodes: SyncFavoriteEpisodesWithFirestoreUseCase,
    private val syncAchievements: SyncAchievementsWithFirestoreUseCase,
    private val syncFavoriteMedia: SyncFavoriteMediaWithFirestoreUseCase
) : CloudUserDataRestorer {

    override suspend fun restore(): Boolean {
        val results = listOf(
            succeeded { syncProfile() },
            succeeded { syncMediaList() },
            succeeded { syncFavoriteEpisodes() },
            succeeded { syncAchievements() },
            succeeded { syncFavoriteMedia() }
        )
        return results.all { it }
    }

    private suspend fun succeeded(block: suspend () -> Result<*>): Boolean {
        return try {
            block() is Result.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }
}
