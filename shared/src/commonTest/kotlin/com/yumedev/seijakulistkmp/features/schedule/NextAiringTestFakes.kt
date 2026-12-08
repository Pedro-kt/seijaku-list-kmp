package com.yumedev.seijakulistkmp.features.schedule

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.schedule.data.local.dao.MediaNextAiringDao
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.MediaNextAiringEntity
import com.yumedev.seijakulistkmp.features.schedule.data.remote.NextAiringRemoteDataSource
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import com.yumedev.seijakulistkmp.features.tracking.data.remote.RemoteNextAiring
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictResolution
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStats
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal fun listEntry(
    mediaId: Int,
    status: MediaListStatus = MediaListStatus.CURRENT,
    title: String = "Anime $mediaId"
) = MediaListEntry(
    id = mediaId.toLong(),
    mediaId = mediaId,
    mediaType = MediaType.ANIME,
    status = status,
    progress = 0,
    progressVolumes = null,
    repeatCount = 0,
    score = null,
    startDate = null,
    finishDate = null,
    notes = null,
    priority = MediaListPriority.LOW,
    createdAt = 0,
    updatedAt = 0,
    mediaInfo = CachedMediaInfo(
        title = title,
        coverImage = null,
        totalEpisodes = null,
        totalChapters = null,
        totalVolumes = null
    )
)

internal class FakeMediaNextAiringDao : MediaNextAiringDao {
    val rows = MutableStateFlow<Map<Int, MediaNextAiringEntity>>(emptyMap())

    override fun observeAll(): Flow<List<MediaNextAiringEntity>> = rows.map { it.values.toList() }

    override suspend fun getAll(): List<MediaNextAiringEntity> = rows.value.values.toList()

    override suspend fun upsertAll(entries: List<MediaNextAiringEntity>) {
        rows.value = rows.value + entries.associateBy { it.mediaId }
    }

    override suspend fun deleteNotIn(mediaIds: List<Int>) {
        rows.value = rows.value.filterKeys { it in mediaIds }
    }

    override suspend fun deleteAll() {
        rows.value = emptyMap()
    }
}

internal class FakeNextAiringRemoteDataSource : NextAiringRemoteDataSource {
    var response: List<RemoteNextAiring> = emptyList()
    var error: Exception? = null
    val requests = mutableListOf<List<Int>>()

    override suspend fun findNextAiring(ids: List<Int>): List<RemoteNextAiring> {
        requests += ids
        error?.let { throw it }
        return response.filter { it.mediaId in ids }
    }
}

internal class FakeNextAiringRepository : NextAiringRepository {
    val nextAiring = MutableStateFlow<Map<Int, NextAiring>>(emptyMap())

    override fun observeNextAiring(): Flow<Map<Int, NextAiring>> = nextAiring

    override suspend fun refresh(mediaIds: Set<Int>, force: Boolean): Result<Unit> = Result.Success(Unit)
}

internal class FakeWatchingListRepository : MediaListRepository {
    val entries = MutableStateFlow<List<MediaListEntry>>(emptyList())

    override fun observeList(mediaType: MediaType, status: MediaListStatus?): Flow<List<MediaListEntry>> =
        entries.map { list ->
            list.filter { it.mediaType == mediaType && (status == null || it.status == status) }
        }

    override suspend fun addToList(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus,
        mediaInfo: CachedMediaInfo,
        progress: Int?,
        progressVolumes: Int?,
        score: Float?,
        startDate: String?,
        notes: String?,
        repeatCount: Int?,
        priority: MediaListPriority?,
        idMal: Int?
    ): Result<MediaListEntry> = unused()

    override suspend fun updateEntry(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus?,
        progress: Int?,
        progressVolumes: Int?,
        score: Float?,
        startDate: String?,
        finishDate: String?,
        notes: String?,
        repeatCount: Int?,
        priority: MediaListPriority?,
        mediaStatus: String?
    ): Result<MediaListEntry> = unused()

    override suspend fun updateCachedMediaStatus(
        mediaId: Int,
        mediaType: MediaType,
        mediaStatus: String
    ): Result<MediaListEntry> = unused()

    override suspend fun restoreProgress(previous: MediaListEntry): Result<MediaListEntry> = unused()

    override suspend fun removeFromList(mediaId: Int, mediaType: MediaType): Result<Unit> = unused()

    override suspend fun getEntry(mediaId: Int, mediaType: MediaType): Result<MediaListEntry?> = unused()

    override fun observeEntry(mediaId: Int, mediaType: MediaType): Flow<MediaListEntry?> = unused()

    override fun observeFilteredList(
        mediaType: MediaType,
        statuses: List<MediaListStatus>,
        sortBy: MediaListSortOption,
        ascending: Boolean
    ): Flow<List<MediaListEntry>> = unused()

    override fun searchList(query: String): Flow<List<MediaListEntry>> = unused()

    override fun observeStats(mediaType: MediaType): Flow<MediaListStats> = unused()

    override suspend fun resolveConflict(
        conflict: ImportConflict,
        resolution: ConflictResolution
    ): Result<MediaListEntry> = unused()

    override suspend fun resolveAllConflicts(
        conflicts: List<ImportConflict>,
        resolution: ConflictResolution
    ): Result<List<MediaListEntry>> = unused()

    override suspend fun syncWithAniList(): Result<Unit> = unused()

    override suspend fun getUnsyncedEntries(): List<MediaListEntry> = unused()

    override suspend fun getAllEntries(): List<MediaListEntry> = unused()

    override fun observeFavorites(mediaType: MediaType): Flow<List<MediaListEntry>> = unused()

    override suspend fun getFavorites(mediaType: MediaType): Result<List<MediaListEntry>> = unused()

    override suspend fun setFavoritePosition(
        mediaId: Int,
        mediaType: MediaType,
        position: Int
    ): Result<MediaListEntry> = unused()

    override suspend fun removeFavorite(mediaId: Int, mediaType: MediaType): Result<Unit> = unused()

    override suspend fun reorderFavorites(
        mediaType: MediaType,
        reorderedEntries: List<Pair<Int, Int>>
    ): Result<Unit> = unused()

    private fun unused(): Nothing = error("Not used in these tests")
}
