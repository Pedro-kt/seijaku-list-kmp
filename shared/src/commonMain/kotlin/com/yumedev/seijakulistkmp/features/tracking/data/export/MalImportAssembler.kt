package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.data.mapper.toDomain
import com.yumedev.seijakulistkmp.features.tracking.data.remote.LookupMedia
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ErrorReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportError
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class MalLookupRequest(
    val malIds: List<Int>,
    val aniListIds: List<Int>
) {
    val isEmpty: Boolean get() = malIds.isEmpty() && aniListIds.isEmpty()
}

data class MalImportPlan(
    val toInsert: List<MediaListEntryEntity>,
    val successful: List<MediaListEntry>,
    val conflicts: List<ImportConflict>,
    val errors: List<ImportError>,
    val totalProcessed: Int
) {
    fun toImportResult(): ImportResult = ImportResult(
        successful = successful,
        conflicts = conflicts,
        errors = errors,
        totalProcessed = totalProcessed
    )
}

object MalImportAssembler {

    fun idsToLookup(parsed: MalParseResult): MalLookupRequest {
        val entries = dedupByFileId(parsed.entries)
        return MalLookupRequest(
            malIds = entries
                .filter { it.aniListId == null }
                .mapNotNull { it.malId }
                .distinct(),
            aniListIds = entries
                .filter { it.aniListId != null && it.fileMedia == null }
                .mapNotNull { it.aniListId }
                .distinct()
        )
    }

    fun resolvedAniListIds(
        parsed: MalParseResult,
        lookupsByMalId: Map<Int, LookupMedia>
    ): Set<Int> {
        return parsed.entries.mapNotNull { entry ->
            entry.aniListId ?: entry.malId?.let { lookupsByMalId[it]?.id }
        }.toSet()
    }

    fun assemble(
        parsed: MalParseResult,
        lookupsByMalId: Map<Int, LookupMedia>,
        lookupsByAniListId: Map<Int, LookupMedia>,
        existingByAniListId: Map<Int, MediaListEntryEntity>,
        now: Long
    ): MalImportPlan {
        val mediaType = parsed.mediaType
        val errors = mutableListOf<IndexedValue<ImportError>>()
        val resolved = mutableListOf<ResolvedEntry>()

        dedupByFileId(parsed.entries).forEach { entry ->
            val resolution = resolve(entry, lookupsByMalId, lookupsByAniListId)
            if (resolution == null) {
                errors += IndexedValue(entry.index, notResolvedError(entry, mediaType))
            } else {
                resolved += resolution
            }
        }

        val winners = resolved
            .groupBy { it.aniListId }
            .values
            .map { group -> pickNewest(group) { it.entry } }
            .sortedBy { it.entry.index }

        val toInsert = mutableListOf<MediaListEntryEntity>()
        val successful = mutableListOf<MediaListEntry>()
        val conflicts = mutableListOf<ImportConflict>()

        winners.forEach { item ->
            val entity = buildEntity(item, mediaType, now)
            val existing = existingByAniListId[item.aniListId]
            if (existing != null) {
                val localEntry = existing.toDomain()
                val importedEntry = entity.copy(updatedAt = item.entry.lastUpdatedMs ?: now).toDomain()
                conflicts += ImportConflict(
                    mediaId = item.aniListId,
                    mediaType = mediaType,
                    localEntry = localEntry,
                    importedEntry = importedEntry,
                    conflictReason = determineConflictReason(localEntry, importedEntry)
                )
            } else {
                val total = if (mediaType == MediaType.ANIME) item.media.totalEpisodes else item.media.totalChapters
                val validation = MediaListValidator.validateStatusProgressConsistency(
                    newStatus = item.entry.status,
                    newProgress = item.entry.progress,
                    total = total,
                    mediaStatus = item.media.mediaStatus
                )
                when (validation) {
                    is MediaListValidator.ValidationResult.Valid -> {
                        toInsert += entity
                        successful += entity.toDomain()
                    }
                    is MediaListValidator.ValidationResult.Invalid -> {
                        errors += IndexedValue(
                            item.entry.index,
                            ImportError(
                                mediaId = item.aniListId,
                                mediaType = mediaType,
                                reason = ErrorReason.VALIDATION_FAILED,
                                message = "Validation failed: ${validation.error}",
                                xmlEntryIndex = item.entry.index,
                                title = displayTitle(item.entry, item.media)
                            )
                        )
                    }
                }
            }
        }

        return MalImportPlan(
            toInsert = toInsert,
            successful = successful,
            conflicts = conflicts,
            errors = errors.sortedBy { it.index }.map { it.value },
            totalProcessed = parsed.entries.size
        )
    }

    private data class ResolvedEntry(
        val entry: ParsedMalEntry,
        val aniListId: Int,
        val idMal: Int?,
        val media: CachedMediaInfo,
        val fromLookup: Boolean
    )

    private fun resolve(
        entry: ParsedMalEntry,
        lookupsByMalId: Map<Int, LookupMedia>,
        lookupsByAniListId: Map<Int, LookupMedia>
    ): ResolvedEntry? {
        val aniListId = entry.aniListId
        if (aniListId != null) {
            val lookup = lookupsByAniListId[aniListId]
            val media = lookup?.mediaInfo ?: entry.fileMedia ?: return null
            return ResolvedEntry(
                entry = entry,
                aniListId = aniListId,
                idMal = lookup?.idMal ?: entry.malId,
                media = media,
                fromLookup = lookup != null
            )
        }
        val malId = entry.malId ?: return null
        val lookup = lookupsByMalId[malId] ?: return null
        return ResolvedEntry(
            entry = entry,
            aniListId = lookup.id,
            idMal = lookup.idMal ?: malId,
            media = lookup.mediaInfo,
            fromLookup = true
        )
    }

    private fun notResolvedError(entry: ParsedMalEntry, mediaType: MediaType): ImportError {
        val title = entry.title.takeIf { it.isNotBlank() }
        return if (entry.malId == null && entry.aniListId == null) {
            ImportError(
                mediaId = null,
                mediaType = mediaType,
                reason = ErrorReason.MISSING_REQUIRED_FIELD,
                message = "Missing ID: ${title ?: "#${entry.index + 1}"}",
                xmlEntryIndex = entry.index,
                title = title
            )
        } else {
            ImportError(
                mediaId = entry.malId ?: entry.aniListId,
                mediaType = mediaType,
                reason = ErrorReason.NOT_FOUND_ON_ANILIST,
                message = "Not found on AniList: ${title ?: "#${entry.index + 1}"}",
                xmlEntryIndex = entry.index,
                title = title
            )
        }
    }

    private fun buildEntity(item: ResolvedEntry, mediaType: MediaType, now: Long): MediaListEntryEntity {
        val entry = item.entry
        val media = item.media
        val isAnime = mediaType == MediaType.ANIME
        return MediaListEntryEntity(
            id = 0,
            mediaId = item.aniListId,
            mediaType = mediaType.name,
            status = entry.status.name,
            progress = entry.progress,
            progressVolumes = if (isAnime) null else entry.progressVolumes ?: 0,
            repeatCount = entry.repeatCount,
            score = entry.score,
            startDate = entry.startDate,
            finishDate = entry.finishDate,
            notes = entry.notes,
            priority = 0,
            createdAt = entry.lastUpdatedMs ?: now,
            updatedAt = now,
            anilistEntryId = null,
            isSynced = false,
            needsSync = true,
            mediaTitle = displayTitle(entry, media),
            mediaCoverImage = media.coverImage,
            mediaTotalEpisodes = if (isAnime) media.totalEpisodes else null,
            mediaTotalChapters = if (isAnime) null else media.totalChapters,
            mediaTotalVolumes = if (isAnime) null else media.totalVolumes,
            mediaStatus = media.mediaStatus,
            mediaFormat = media.format,
            mediaStartYear = media.startYear,
            mediaGenres = media.genres?.let { Json.encodeToString(it) },
            mediaStudios = media.studios?.let { Json.encodeToString(it) },
            idMal = item.idMal,
            idMalCheckedAt = if (item.fromLookup) now else null
        )
    }

    private fun displayTitle(entry: ParsedMalEntry, media: CachedMediaInfo): String {
        return media.title.takeIf { it.isNotBlank() } ?: entry.title.ifBlank { "Unknown" }
    }

    private fun dedupByFileId(entries: List<ParsedMalEntry>): List<ParsedMalEntry> {
        val withoutId = entries.filter { it.aniListId == null && it.malId == null }
        val withId = entries
            .filter { it.aniListId != null || it.malId != null }
            .groupBy { entry -> entry.aniListId?.let { "A$it" } ?: "M${entry.malId}" }
            .values
            .map { group -> pickNewest(group) { it } }
        return (withId + withoutId).sortedBy { it.index }
    }

    private fun <T> pickNewest(group: List<T>, entryOf: (T) -> ParsedMalEntry): T {
        return group.reduce { best, candidate ->
            val bestTime = entryOf(best).lastUpdatedMs ?: Long.MIN_VALUE
            val candidateTime = entryOf(candidate).lastUpdatedMs ?: Long.MIN_VALUE
            when {
                candidateTime > bestTime -> candidate
                candidateTime < bestTime -> best
                entryOf(candidate).index < entryOf(best).index -> candidate
                else -> best
            }
        }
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
}
