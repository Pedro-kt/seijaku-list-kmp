package com.yumedev.seijakulistkmp.features.tracking.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.domain.model.resultOf
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictResolution
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStats
import kotlinx.datetime.toLocalDateTime
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaMetadataBackfillScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MediaListRepositoryImpl(
    private val mediaListDao: MediaListDao,
    private val syncScheduler: MediaListSyncScheduler,
    private val metadataBackfillScheduler: MediaMetadataBackfillScheduler
) : MediaListRepository {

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
    ): Result<MediaListEntry> = resultOf {
        syncScheduler.prepare()
        val now = Clock.System.now().toEpochMilliseconds()
        val existingIdMal = if (idMal == null) mediaListDao.getEntryByMedia(mediaId, mediaType.name)?.idMal else null
        val entity = com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity(
            mediaId = mediaId,
            mediaType = mediaType.name,
            status = status.name,
            progress = progress ?: 0,
            progressVolumes = progressVolumes ?: if (mediaType == MediaType.MANGA) 0 else null,
            repeatCount = repeatCount ?: 0,
            score = score,
            startDate = startDate ?: if (status == MediaListStatus.CURRENT) todayIsoDate() else null,
            finishDate = if (status == MediaListStatus.COMPLETED) todayIsoDate() else null,
            notes = notes,
            priority = (priority ?: MediaListPriority.MEDIUM).value,
            createdAt = now,
            updatedAt = now,
            needsSync = true,
            mediaTitle = mediaInfo.title,
            mediaCoverImage = mediaInfo.coverImage,
            mediaTotalEpisodes = mediaInfo.totalEpisodes,
            mediaTotalChapters = mediaInfo.totalChapters,
            mediaTotalVolumes = mediaInfo.totalVolumes,
            mediaStatus = mediaInfo.mediaStatus,
            mediaFormat = mediaInfo.format,
            mediaStartYear = mediaInfo.startYear,
            mediaGenres = mediaInfo.genres?.let { genres ->
                try {
                    Json.encodeToString(genres)
                } catch (e: Exception) {
                    null
                }
            },
            mediaStudios = mediaInfo.studios?.let { studios ->
                try {
                    Json.encodeToString(studios)
                } catch (e: Exception) {
                    null
                }
            },
            idMal = idMal ?: existingIdMal
        )

        val id = mediaListDao.insertEntry(entity)
        val domainEntry = entity.copy(id = id).toDomain()

        syncScheduler.requestSync()
        metadataBackfillScheduler.requestFor(mediaId, mediaType)

        domainEntry
    }

    private fun todayIsoDate(): String {
        val now = kotlinx.datetime.Clock.System.now()
        val localDate = now.toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).date
        return "${localDate.year}-${localDate.monthNumber.toString().padStart(2, '0')}-${localDate.dayOfMonth.toString().padStart(2, '0')}"
    }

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
    ): Result<MediaListEntry> = resultOf {
        syncScheduler.prepare()
        val existing = mediaListDao.getEntryByMedia(mediaId, mediaType.name)
            ?: throw IllegalStateException("Entry not found for mediaId: $mediaId")

        val newStatus = status?.name ?: existing.status
        val isNowCompleted = newStatus == "COMPLETED"
        val wasCompleted = existing.status == "COMPLETED"

        val finalFinishDate = when {
            finishDate != null -> finishDate
            isNowCompleted && existing.finishDate == null -> todayIsoDate()
            wasCompleted && !isNowCompleted -> existing.finishDate
            else -> existing.finishDate
        }

        val isStartingNow = newStatus == "CURRENT" && existing.status != "CURRENT"
        val finalStartDate = startDate
            ?: existing.startDate
            ?: if (isStartingNow) todayIsoDate() else null

        val updated = existing.copy(
            status = newStatus,
            progress = progress ?: existing.progress,
            progressVolumes = progressVolumes ?: existing.progressVolumes,
            score = (score ?: existing.score)?.takeIf { it > 0f },
            startDate = finalStartDate,
            finishDate = finalFinishDate,
            notes = (notes ?: existing.notes)?.takeIf { it.isNotBlank() },
            repeatCount = repeatCount ?: existing.repeatCount,
            priority = priority?.value ?: existing.priority,
            mediaStatus = mediaStatus ?: existing.mediaStatus,
            updatedAt = Clock.System.now().toEpochMilliseconds(),
            needsSync = true
        )

        val hasChanges = updated.copy(updatedAt = existing.updatedAt, needsSync = existing.needsSync) != existing
        if (!hasChanges) {
            return@resultOf existing.toDomain()
        }

        mediaListDao.updateEntry(updated)
        val domainEntry = updated.toDomain()

        syncScheduler.requestSync()

        domainEntry
    }

    override suspend fun restoreProgress(previous: MediaListEntry): Result<MediaListEntry> = resultOf {
        syncScheduler.prepare()
        val existing = mediaListDao.getEntryByMedia(previous.mediaId, previous.mediaType.name)
            ?: throw IllegalStateException("Entry not found for mediaId: ${previous.mediaId}")

        val restored = existing.copy(
            status = previous.status.name,
            progress = previous.progress,
            progressVolumes = previous.progressVolumes,
            repeatCount = previous.repeatCount,
            startDate = previous.startDate,
            finishDate = previous.finishDate,
            updatedAt = Clock.System.now().toEpochMilliseconds(),
            needsSync = true
        )

        mediaListDao.updateEntry(restored)
        syncScheduler.requestSync()
        restored.toDomain()
    }

    override suspend fun updateCachedMediaStatus(
        mediaId: Int,
        mediaType: MediaType,
        mediaStatus: String
    ): Result<MediaListEntry> = resultOf {
        val existing = mediaListDao.getEntryByMedia(mediaId, mediaType.name)
            ?: throw IllegalStateException("Entry not found for mediaId: $mediaId")

        if (existing.mediaStatus == mediaStatus) {
            return@resultOf existing.toDomain()
        }

        val updated = existing.copy(mediaStatus = mediaStatus)
        mediaListDao.updateEntry(updated)
        updated.toDomain()
    }

    override suspend fun removeFromList(mediaId: Int, mediaType: MediaType): Result<Unit> = resultOf {
        mediaListDao.deleteByMedia(mediaId, mediaType.name)
        syncScheduler.requestRemoteDelete(mediaId, mediaType)
    }

    override suspend fun getEntry(mediaId: Int, mediaType: MediaType): Result<MediaListEntry?> = resultOf {
        mediaListDao.getEntryByMedia(mediaId, mediaType.name)?.toDomain()
    }

    override fun observeEntry(mediaId: Int, mediaType: MediaType): Flow<MediaListEntry?> {
        return mediaListDao.observeEntryByMedia(mediaId, mediaType.name)
            .map { it?.toDomain() }
    }

    override fun observeList(
        mediaType: MediaType,
        status: MediaListStatus?
    ): Flow<List<MediaListEntry>> {
        return if (status != null) {
            mediaListDao.observeEntriesByTypeAndStatus(mediaType.name, status.name)
        } else {
            mediaListDao.observeEntriesByType(mediaType.name)
        }.map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeFilteredList(
        mediaType: MediaType,
        statuses: List<MediaListStatus>,
        sortBy: MediaListSortOption,
        ascending: Boolean
    ): Flow<List<MediaListEntry>> {
        return mediaListDao.observeEntriesFiltered(
            mediaType = mediaType.name,
            statusFilter = statuses.isNotEmpty(),
            statuses = statuses.map { it.name },
            sortBy = sortBy.name,
            ascending = ascending
        ).map { entities -> entities.map { it.toDomain() } }
    }

    override fun searchList(query: String): Flow<List<MediaListEntry>> {
        return mediaListDao.searchEntries(query)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun observeStats(mediaType: MediaType): Flow<MediaListStats> {
        return observeList(mediaType, null).map { entries ->
            MediaListStats(
                totalEntries = entries.size,
                currentCount = entries.count { it.status == MediaListStatus.CURRENT },
                completedCount = entries.count { it.status == MediaListStatus.COMPLETED },
                planningCount = entries.count { it.status == MediaListStatus.PLANNING },
                droppedCount = entries.count { it.status == MediaListStatus.DROPPED },
                pausedCount = entries.count { it.status == MediaListStatus.PAUSED },
                repeatingCount = entries.count { it.status == MediaListStatus.REPEATING },
                totalProgress = entries.sumOf { it.progress },
                averageScore = entries.mapNotNull { it.score }.average().takeIf { !it.isNaN() }?.toFloat(),
                totalMinutesWatched = if (mediaType == MediaType.ANIME) {
                    entries.sumOf { it.progress * 24 }
                } else 0,
                totalVolumesRead = if (mediaType == MediaType.MANGA) {
                    entries.sumOf { it.progressVolumes ?: 0 }
                } else 0
            )
        }
    }

    override suspend fun syncWithAniList(): Result<Unit> {
        // TODO: Future implementation
        return Result.failure(NotImplementedError("AniList sync not yet implemented"))
    }

    override suspend fun getUnsyncedEntries(): List<MediaListEntry> {
        return mediaListDao.getUnsyncedEntries().map { it.toDomain() }
    }

    override suspend fun getAllEntries(): List<MediaListEntry> {
        return mediaListDao.getAllEntries().map { it.toDomain() }
    }

    override suspend fun resolveConflict(
        conflict: ImportConflict,
        resolution: ConflictResolution
    ): Result<MediaListEntry> = resultOf {
        syncScheduler.prepare()
        val local = conflict.localEntry
        val imported = conflict.importedEntry
        val existing = mediaListDao.getEntryByMedia(conflict.mediaId, conflict.mediaType.name)
            ?: local.toEntity()
        val now = Clock.System.now().toEpochMilliseconds()

        val resolved = when (resolution) {
            is ConflictResolution.KeepLocal -> existing
            is ConflictResolution.UseImported -> existing.copy(
                status = imported.status.name,
                progress = imported.progress,
                progressVolumes = imported.progressVolumes,
                score = imported.score,
                startDate = imported.startDate,
                finishDate = imported.finishDate,
                notes = imported.notes,
                repeatCount = imported.repeatCount
            ).withMediaInfo(imported)
            is ConflictResolution.MergeFields -> existing.copy(
                status = (if (resolution.useLocalStatus) local.status else imported.status).name,
                progress = if (resolution.useLocalProgress) local.progress else imported.progress,
                score = if (resolution.useLocalScore) local.score else imported.score,
                notes = if (resolution.useLocalNotes) local.notes else imported.notes,
                startDate = if (resolution.useLocalDates) local.startDate else imported.startDate,
                finishDate = if (resolution.useLocalDates) local.finishDate else imported.finishDate
            )
        }

        val entity = resolved.copy(
            idMal = existing.idMal ?: imported.idMal,
            updatedAt = now,
            needsSync = true
        )
        mediaListDao.updateEntry(entity)

        syncScheduler.requestSync()

        entity.toDomain()
    }

    private fun MediaListEntryEntity.withMediaInfo(source: MediaListEntry): MediaListEntryEntity {
        val info = source.mediaInfo ?: return this
        return copy(
            mediaTitle = info.title.takeIf { it.isNotBlank() } ?: mediaTitle,
            mediaCoverImage = info.coverImage ?: mediaCoverImage,
            mediaTotalEpisodes = info.totalEpisodes ?: mediaTotalEpisodes,
            mediaTotalChapters = info.totalChapters ?: mediaTotalChapters,
            mediaTotalVolumes = info.totalVolumes ?: mediaTotalVolumes,
            mediaStatus = source.mediaStatus ?: info.mediaStatus ?: mediaStatus,
            mediaFormat = info.format ?: mediaFormat,
            mediaStartYear = info.startYear ?: mediaStartYear,
            mediaGenres = info.genres?.let { Json.encodeToString(it) } ?: mediaGenres,
            mediaStudios = info.studios?.let { Json.encodeToString(it) } ?: mediaStudios
        )
    }

    override suspend fun resolveAllConflicts(
        conflicts: List<ImportConflict>,
        resolution: ConflictResolution
    ): Result<List<MediaListEntry>> = resultOf {
        conflicts.map { conflict ->
            resolveConflict(conflict, resolution).getOrThrow()
        }
    }

    override fun observeFavorites(mediaType: MediaType): Flow<List<MediaListEntry>> {
        return mediaListDao.observeFavoritesByType(mediaType.name)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getFavorites(mediaType: MediaType): Result<List<MediaListEntry>> = resultOf {
        mediaListDao.getFavoritesByType(mediaType.name).map { it.toDomain() }
    }

    override suspend fun setFavoritePosition(
        mediaId: Int,
        mediaType: MediaType,
        position: Int
    ): Result<MediaListEntry> = resultOf {
        require(position in 1..5) { "Favorite position must be between 1 and 5" }

        syncScheduler.prepare()
        val now = Clock.System.now().toEpochMilliseconds()
        mediaListDao.updateFavoritePosition(
            mediaId = mediaId,
            mediaType = mediaType.name,
            position = position,
            updatedAt = now
        )

        val domainEntry = mediaListDao.getEntryByMedia(mediaId, mediaType.name)?.toDomain()
            ?: throw IllegalStateException("Entry not found after update")

        syncScheduler.requestSync()

        domainEntry
    }

    override suspend fun removeFavorite(mediaId: Int, mediaType: MediaType): Result<Unit> = resultOf {
        syncScheduler.prepare()
        val now = Clock.System.now().toEpochMilliseconds()
        mediaListDao.removeFavorite(mediaId, mediaType.name, now)

        mediaListDao.getEntryByMedia(mediaId, mediaType.name)
            ?: throw IllegalStateException("Entry not found after update")

        syncScheduler.requestSync()
    }

    override suspend fun reorderFavorites(
        mediaType: MediaType,
        reorderedEntries: List<Pair<Int, Int>>
    ): Result<Unit> = resultOf {
        syncScheduler.prepare()
        val now = Clock.System.now().toEpochMilliseconds()
        reorderedEntries.forEach { (mediaId, newPosition) ->
            require(newPosition in 1..5) { "Favorite position must be between 1 and 5" }
            mediaListDao.updateFavoritePosition(
                mediaId = mediaId,
                mediaType = mediaType.name,
                position = newPosition,
                updatedAt = now
            )

            mediaListDao.getEntryByMedia(mediaId, mediaType.name)
                ?: throw IllegalStateException("Entry not found after update")
        }
        syncScheduler.requestSync()
    }
}
