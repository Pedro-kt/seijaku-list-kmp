package com.yumedev.seijakulistkmp.features.tracking.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository

class RestoreListEntryUseCase(
    private val repository: MediaListRepository,
    private val updateProfileStatisticsUseCase: UpdateProfileStatisticsUseCase
) {
    suspend operator fun invoke(previous: MediaListEntry): Result<MediaListEntry> {
        val result = repository.restoreProgress(previous)
        if (result is Result.Success) {
            updateProfileStatisticsUseCase()
        }
        return result
    }
}
