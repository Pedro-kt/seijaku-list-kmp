package com.yumedev.seijakulistkmp.features.detail.domain.usecase

import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import com.yumedev.seijakulistkmp.features.detail.domain.repository.MediaDetailRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.first

class CompleteFavoriteMediaMetadataUseCase(
    private val favoriteMediaRepository: FavoriteMediaRepository,
    private val mediaDetailRepository: MediaDetailRepository
) {
    suspend operator fun invoke() {
        val missing = favoriteMediaRepository.getMissingMetadata()
        if (missing.isEmpty()) return

        var completed = 0
        missing.forEach { favorite ->
            try {
                val detail = when (val load = mediaDetailRepository.observeDetail(favorite.id, favorite.type).first()) {
                    is DetailLoad.Cached -> load.detail
                    is DetailLoad.Fresh -> load.detail
                    is DetailLoad.Failed -> null
                } ?: return@forEach
                favoriteMediaRepository.updateMetadata(favorite.id, favorite.type, detail.title, detail.coverImageUrl)
                completed++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return@forEach
            }
        }

        if (completed > 0) favoriteMediaRepository.uploadPending()
    }
}
