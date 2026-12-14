package com.yumedev.seijakulistkmp.features.detail.data.repository

import com.yumedev.seijakulistkmp.features.detail.data.local.MediaDetailLocalDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.MediaDetailRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.domain.model.DetailLoad
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.MediaDetailRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MediaDetailRepositoryImpl(
    private val remote: MediaDetailRemoteDataSource,
    private val local: MediaDetailLocalDataSource
) : MediaDetailRepository {

    override fun observeDetail(id: Int, type: MediaType): Flow<DetailLoad> = flow {
        val stored = safeLocal { local.get(id, type) } ?: safeLocal { local.fromListEntry(id, type) }
        if (stored != null) emit(DetailLoad.Cached(stored))

        val result = fetchAndStore(id, type)
        result.fold(
            onSuccess = { emit(DetailLoad.Fresh(it)) },
            onFailure = { emit(DetailLoad.Failed(error = it, hasData = stored != null)) }
        )
    }

    override suspend fun getAnimeDetail(id: Int): Result<MediaDetail> = fetchAndStore(id, MediaType.ANIME)

    override suspend fun getMangaDetail(id: Int): Result<MediaDetail> = fetchAndStore(id, MediaType.MANGA)

    private suspend fun fetchAndStore(id: Int, type: MediaType): Result<MediaDetail> {
        val detail = try {
            remote.fetch(id, type)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.failure(e)
        }
        safeLocal { local.save(detail) }
        return Result.success(detail)
    }

    private suspend fun <T> safeLocal(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
