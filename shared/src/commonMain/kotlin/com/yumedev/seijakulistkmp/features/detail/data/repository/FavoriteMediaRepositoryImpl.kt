package com.yumedev.seijakulistkmp.features.detail.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteMediaDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.detail.data.mapper.toDto
import com.yumedev.seijakulistkmp.features.detail.data.mapper.toEntity
import com.yumedev.seijakulistkmp.features.detail.data.remote.FavoriteMediaRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteMedia
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock

class FavoriteMediaRepositoryImpl(
    private val dao: FavoriteMediaDao,
    private val remote: FavoriteMediaRemoteDataSource,
    private val currentUserId: suspend () -> String?,
    private val scope: CoroutineScope,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) : FavoriteMediaRepository {

    private val remoteMutex = Mutex()

    override fun observeIsFavorite(id: Int, type: MediaType): Flow<Boolean> =
        dao.observeIsFavorite(id, type.name).distinctUntilChanged()

    override fun observeAll(type: MediaType): Flow<List<FavoriteMedia>> =
        dao.observeAll(type.name).map { entities -> entities.mapNotNull { it.toDomain() } }

    override suspend fun setFavorite(
        id: Int,
        type: MediaType,
        favorite: Boolean,
        title: String?,
        coverImageUrl: String?
    ) {
        if (favorite) {
            val entity = FavoriteMediaEntity(
                mediaId = id,
                mediaType = type.name,
                addedAt = now(),
                title = title,
                coverImageUrl = coverImageUrl
            )
            dao.insert(entity)
            val uid = userIdOrNull() ?: return
            scope.launch { remoteMutex.withLock { upload(uid, entity) } }
        } else {
            dao.delete(id, type.name)
            val uid = userIdOrNull() ?: return
            scope.launch {
                remoteMutex.withLock {
                    if (!dao.isFavorite(id, type.name)) remote.delete(uid, id, type.name)
                }
            }
        }
    }

    override suspend fun syncWithCloud(): Result<Unit> {
        val uid = userIdOrNull() ?: return Result.Failure(Exception("User not authenticated"))
        val cloudResult = remote.getAll(uid)
        if (cloudResult is Result.Failure) return cloudResult
        val cloud = (cloudResult as Result.Success).data.filter { dto ->
            MediaType.entries.any { it.name == dto.mediaType }
        }

        remoteMutex.withLock {
            val local = dao.getAll().associateBy { it.mediaId to it.mediaType }
            val cloudKeys = cloud.map { it.mediaId to it.mediaType }.toSet()

            cloud.forEach { dto ->
                val existing = local[dto.mediaId to dto.mediaType]
                when {
                    existing == null -> dao.insert(dto.toEntity(syncedAt = dto.syncedAt ?: now()))
                    existing.title == null && dto.title != null -> dao.insert(
                        existing.copy(title = dto.title, coverImageUrl = dto.coverImageUrl)
                    )
                }
            }

            local.values
                .filter { it.syncedAt == null || (it.mediaId to it.mediaType) !in cloudKeys }
                .forEach { upload(uid, it) }
        }
        return Result.Success(Unit)
    }

    override suspend fun uploadPending() {
        val uid = userIdOrNull() ?: return
        remoteMutex.withLock {
            dao.getUnsynced().forEach { upload(uid, it) }
        }
    }

    override suspend fun pendingCount(): Int = dao.countUnsynced()

    override suspend fun getMissingMetadata(): List<FavoriteMedia> =
        dao.getMissingMetadata().mapNotNull { it.toDomain() }

    override suspend fun updateMetadata(id: Int, type: MediaType, title: String, coverImageUrl: String?) {
        dao.updateMetadata(id, type.name, title, coverImageUrl)
    }

    private suspend fun upload(uid: String, entity: FavoriteMediaEntity) {
        val current = dao.get(entity.mediaId, entity.mediaType) ?: return
        if (current.addedAt != entity.addedAt) return
        val result = remote.save(uid, current.toDto())
        if (result is Result.Success) {
            dao.markSynced(current.mediaId, current.mediaType, current.addedAt, now())
        }
    }

    private suspend fun userIdOrNull(): String? = try {
        currentUserId()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
