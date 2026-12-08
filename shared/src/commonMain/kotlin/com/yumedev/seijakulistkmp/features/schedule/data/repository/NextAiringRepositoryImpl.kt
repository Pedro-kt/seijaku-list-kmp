package com.yumedev.seijakulistkmp.features.schedule.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.schedule.data.local.dao.MediaNextAiringDao
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.MediaNextAiringEntity
import com.yumedev.seijakulistkmp.features.schedule.data.remote.NextAiringRemoteDataSource
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock

class NextAiringRepositoryImpl(
    private val dao: MediaNextAiringDao,
    private val remoteDataSource: NextAiringRemoteDataSource,
    private val nowEpochSeconds: () -> Long = { Clock.System.now().epochSeconds }
) : NextAiringRepository {

    private val mutex = Mutex()

    override fun observeNextAiring(): Flow<Map<Int, NextAiring>> =
        dao.observeAll().map { entries ->
            entries.mapNotNull { it.toDomain() }.associateBy { it.mediaId }
        }

    override suspend fun refresh(mediaIds: Set<Int>, force: Boolean): Result<Unit> = mutex.withLock {
        try {
            if (mediaIds.isEmpty()) {
                dao.deleteAll()
                return@withLock Result.Success(Unit)
            }

            val now = nowEpochSeconds()
            val stored = dao.getAll().associateBy { it.mediaId }
            if (force || isStale(mediaIds, stored, now)) {
                val remote = remoteDataSource.findNextAiring(mediaIds.toList()).associateBy { it.mediaId }
                dao.upsertAll(
                    mediaIds.map { mediaId ->
                        val item = remote[mediaId]
                        MediaNextAiringEntity(
                            mediaId = mediaId,
                            nextEpisode = item?.episode,
                            nextAiringAt = item?.airingAt,
                            fetchedAt = now
                        )
                    }
                )
            }
            dao.deleteNotIn(mediaIds.toList())
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    private fun isStale(
        mediaIds: Set<Int>,
        stored: Map<Int, MediaNextAiringEntity>,
        now: Long
    ): Boolean = mediaIds.any { mediaId ->
        val entry = stored[mediaId] ?: return@any true
        val expired = now - entry.fetchedAt >= MAX_AGE_SECONDS
        val aired = entry.nextAiringAt?.let { it <= now } ?: false
        expired || aired
    }

    private fun MediaNextAiringEntity.toDomain(): NextAiring? {
        val episode = nextEpisode ?: return null
        val airingAt = nextAiringAt ?: return null
        return NextAiring(mediaId = mediaId, episode = episode, airingAt = airingAt)
    }

    private companion object {
        const val MAX_AGE_SECONDS = 3 * 60 * 60L
    }
}
