package com.yumedev.seijakulistkmp.features.tracking.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.domain.model.resultOf
import com.yumedev.seijakulistkmp.features.tracking.data.export.MALXmlMapper
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictResolution
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ErrorReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportError
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStats
import kotlinx.datetime.toLocalDateTime
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.DeleteMediaListEntryFromFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MediaListRepositoryImpl(
    private val mediaListDao: MediaListDao,
    private val malXmlMapper: MALXmlMapper,
    private val syncScheduler: MediaListSyncScheduler,
    private val deleteFromFirestoreUseCase: DeleteMediaListEntryFromFirestoreUseCase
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
        priority: MediaListPriority?
    ): Result<MediaListEntry> = resultOf {
        syncScheduler.prepare()
        val now = System.currentTimeMillis()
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
            }
        )

        val id = mediaListDao.insertEntry(entity)
        val domainEntry = entity.copy(id = id).toDomain()

        syncScheduler.requestSync()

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
            score = score ?: existing.score,
            startDate = finalStartDate,
            finishDate = finalFinishDate,
            notes = notes ?: existing.notes,
            repeatCount = repeatCount ?: existing.repeatCount,
            priority = priority?.value ?: existing.priority,
            mediaStatus = mediaStatus ?: existing.mediaStatus,
            updatedAt = System.currentTimeMillis(),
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
        deleteFromFirestoreUseCase(mediaId, mediaType)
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

    override suspend fun importFromMAL(xmlContent: String, mediaType: MediaType): Result<ImportResult> = resultOf {

        val parsedEntries = try {
            malXmlMapper.parseMALXml(xmlContent, mediaType)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }

        val successful = mutableListOf<MediaListEntry>()
        val conflicts = mutableListOf<ImportConflict>()
        val errors = mutableListOf<ImportError>()

        parsedEntries.forEachIndexed { index, entity ->
            try {
                val existingEntry = mediaListDao.getEntryByMedia(entity.mediaId, entity.mediaType)

                if (existingEntry != null) {
                    val localEntry = existingEntry.toDomain()
                    val importedEntry = entity.toDomain()

                    val conflictReason = determineConflictReason(localEntry, importedEntry)

                    conflicts.add(
                        ImportConflict(
                            mediaId = entity.mediaId,
                            mediaType = MediaType.valueOf(entity.mediaType),
                            localEntry = localEntry,
                            importedEntry = importedEntry,
                            conflictReason = conflictReason
                        )
                    )
                } else {
                    val domainEntry = entity.toDomain()
                    val mediaTypeEnum = MediaType.valueOf(entity.mediaType)
                    val total = if (mediaTypeEnum == MediaType.ANIME) {
                        domainEntry.mediaInfo?.totalEpisodes
                    } else {
                        domainEntry.mediaInfo?.totalChapters
                    }

                    val validationResult = MediaListValidator.validateStatusProgressConsistency(
                        newStatus = MediaListStatus.valueOf(entity.status),
                        newProgress = domainEntry.progress,
                        total = total,
                        mediaStatus = entity.mediaStatus
                    )

                    when (validationResult) {
                        is MediaListValidator.ValidationResult.Valid -> {
                            mediaListDao.insertEntry(entity)
                            successful.add(domainEntry)
                        }
                        is MediaListValidator.ValidationResult.Invalid -> {
                            errors.add(
                                ImportError(
                                    mediaId = entity.mediaId,
                                    mediaType = mediaTypeEnum,
                                    reason = ErrorReason.VALIDATION_FAILED,
                                    message = "Validation failed: ${validationResult.error}",
                                    xmlEntryIndex = index
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                errors.add(
                    ImportError(
                        mediaId = entity.mediaId,
                        mediaType = MediaType.valueOf(entity.mediaType),
                        reason = ErrorReason.UNKNOWN,
                        message = e.message ?: "Unknown error occurred",
                        xmlEntryIndex = index
                    )
                )
            }
        }

        ImportResult(
            successful = successful,
            conflicts = conflicts,
            errors = errors,
            totalProcessed = parsedEntries.size
        )
    }

    private fun determineConflictReason(
        localEntry: MediaListEntry,
        importedEntry: MediaListEntry
    ): ConflictReason {
        return when {
            localEntry.updatedAt > importedEntry.updatedAt -> ConflictReason.NEWER_LOCAL_UPDATE
            importedEntry.updatedAt > localEntry.updatedAt -> ConflictReason.NEWER_IMPORT_UPDATE
            localEntry.status != importedEntry.status -> ConflictReason.DIFFERENT_STATUS
            localEntry.progress != importedEntry.progress -> ConflictReason.DIFFERENT_PROGRESS
            else -> ConflictReason.ALREADY_EXISTS
        }
    }

    override suspend fun exportToMAL(mediaType: MediaType): Result<String> = resultOf {
        val entries = mediaListDao.observeEntriesByType(mediaType.name).first()
        malXmlMapper.generateMALXml(entries, mediaType)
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
        val entryToSave = when (resolution) {
            is ConflictResolution.KeepLocal -> {
                conflict.localEntry.copy(
                    updatedAt = System.currentTimeMillis(),
                    needsSync = true
                )
            }
            is ConflictResolution.UseImported -> {
                conflict.localEntry.copy(
                    status = conflict.importedEntry.status,
                    progress = conflict.importedEntry.progress,
                    progressVolumes = conflict.importedEntry.progressVolumes,
                    score = conflict.importedEntry.score,
                    startDate = conflict.importedEntry.startDate,
                    finishDate = conflict.importedEntry.finishDate,
                    notes = conflict.importedEntry.notes,
                    repeatCount = conflict.importedEntry.repeatCount,
                    priority = conflict.importedEntry.priority,
                    updatedAt = System.currentTimeMillis(),
                    needsSync = true
                )
            }
            is ConflictResolution.MergeFields -> {
                conflict.localEntry.copy(
                    status = if (resolution.useLocalStatus) conflict.localEntry.status else conflict.importedEntry.status,
                    progress = if (resolution.useLocalProgress) conflict.localEntry.progress else conflict.importedEntry.progress,
                    score = if (resolution.useLocalScore) conflict.localEntry.score else conflict.importedEntry.score,
                    notes = if (resolution.useLocalNotes) conflict.localEntry.notes else conflict.importedEntry.notes,
                    startDate = if (resolution.useLocalDates) conflict.localEntry.startDate else conflict.importedEntry.startDate,
                    finishDate = if (resolution.useLocalDates) conflict.localEntry.finishDate else conflict.importedEntry.finishDate,
                    updatedAt = System.currentTimeMillis(),
                    needsSync = true
                )
            }
        }

        val entity = entryToSave.toEntity()
        mediaListDao.updateEntry(entity)
        entryToSave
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
        val now = System.currentTimeMillis()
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
        val now = System.currentTimeMillis()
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
        val now = System.currentTimeMillis()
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
