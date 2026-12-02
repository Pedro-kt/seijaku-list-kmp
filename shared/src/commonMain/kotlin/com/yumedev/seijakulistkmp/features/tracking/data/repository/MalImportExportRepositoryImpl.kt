package com.yumedev.seijakulistkmp.features.tracking.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.tracking.data.export.MALXmlMapper
import com.yumedev.seijakulistkmp.features.tracking.data.export.MALXmlParseException
import com.yumedev.seijakulistkmp.features.tracking.data.export.MalImportAssembler
import com.yumedev.seijakulistkmp.features.tracking.data.export.MalImportPlan
import com.yumedev.seijakulistkmp.features.tracking.data.export.MalParseResult
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListLookupException
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListMediaLookupDataSource
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListNetworkException
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListRateLimitedException
import com.yumedev.seijakulistkmp.features.tracking.data.remote.LookupMedia
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MalIdBackfillScheduler
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ExportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportFailure
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MalImportExportRepository
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlin.coroutines.cancellation.CancellationException

class MalImportExportRepositoryImpl(
    private val mediaListDao: MediaListDao,
    private val malXmlMapper: MALXmlMapper,
    private val lookupDataSource: AniListMediaLookupDataSource,
    private val backfillScheduler: MalIdBackfillScheduler,
    private val syncScheduler: MediaListSyncScheduler,
    private val authRepository: AuthRepository
) : MalImportExportRepository {

    override suspend fun importFromMAL(
        xml: String,
        type: MediaType,
        onProgress: suspend (ImportProgress) -> Unit
    ): Result<ImportResult> {
        val parsed = try {
            malXmlMapper.parse(xml, type)
        } catch (e: CancellationException) {
            throw e
        } catch (e: MALXmlParseException) {
            return Result.Failure(ImportFailure.InvalidFile(e.message ?: "Invalid file", e))
        } catch (e: Exception) {
            return Result.Failure(ImportFailure.InvalidFile(e.message ?: "Invalid file", e))
        }

        val lookups = when (val resolved = resolveLookups(parsed, type, onProgress)) {
            is Result.Success -> resolved.data
            is Result.Failure -> return resolved
        }

        val plan = try {
            val resolvedIds = MalImportAssembler.resolvedAniListIds(parsed, lookups.byMalId)
            val existing = loadExisting(resolvedIds, type)
            MalImportAssembler.assemble(
                parsed = parsed,
                lookupsByMalId = lookups.byMalId,
                lookupsByAniListId = lookups.byAniListId,
                existingByAniListId = existing,
                now = Clock.System.now().toEpochMilliseconds()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.Failure(e)
        }

        onProgress(ImportProgress.Saving)

        try {
            save(plan)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return Result.Failure(e)
        }

        if (plan.toInsert.isNotEmpty() && hasSession()) {
            syncScheduler.flushInBackground()
        }

        return Result.Success(plan.toImportResult())
    }

    override suspend fun exportToMAL(type: MediaType): Result<ExportResult> {
        return try {
            completeMissingMalIds(type)
            val entries = mediaListDao.observeEntriesByType(type.name).first()
            Result.Success(malXmlMapper.generate(entries, type))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    private suspend fun resolveLookups(
        parsed: MalParseResult,
        type: MediaType,
        onProgress: suspend (ImportProgress) -> Unit
    ): Result<Lookups> {
        val request = MalImportAssembler.idsToLookup(parsed)
        val malCount = request.malIds.size
        val total = malCount + request.aniListIds.size
        onProgress(ImportProgress.Resolving(done = 0, total = total))
        if (request.isEmpty) return Result.Success(Lookups(emptyMap(), emptyMap()))

        return try {
            val byMal = if (request.malIds.isNotEmpty()) {
                lookupDataSource.findByMalIds(request.malIds, type) { done, _ ->
                    onProgress(ImportProgress.Resolving(done = done, total = total))
                }
            } else {
                emptyList()
            }
            val byAniList = if (request.aniListIds.isNotEmpty()) {
                lookupDataSource.findByIds(request.aniListIds, type) { done, _ ->
                    onProgress(ImportProgress.Resolving(done = malCount + done, total = total))
                }
            } else {
                emptyList()
            }
            Result.Success(
                Lookups(
                    byMalId = indexByMalId(byMal),
                    byAniListId = byAniList.associateBy { it.id }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: AniListNetworkException) {
            Result.Failure(ImportFailure.NoConnection(e))
        } catch (e: AniListRateLimitedException) {
            Result.Failure(ImportFailure.AniListUnavailable(e))
        } catch (e: AniListLookupException) {
            Result.Failure(ImportFailure.AniListUnavailable(e))
        } catch (e: Exception) {
            Result.Failure(ImportFailure.AniListUnavailable(e))
        }
    }

    private fun indexByMalId(lookups: List<LookupMedia>): Map<Int, LookupMedia> {
        val result = LinkedHashMap<Int, LookupMedia>()
        lookups.forEach { lookup ->
            val idMal = lookup.idMal ?: return@forEach
            if (!result.containsKey(idMal)) result[idMal] = lookup
        }
        return result
    }

    private suspend fun loadExisting(
        aniListIds: Set<Int>,
        type: MediaType
    ): Map<Int, MediaListEntryEntity> {
        if (aniListIds.isEmpty()) return emptyMap()
        return aniListIds
            .chunked(EXISTING_QUERY_CHUNK)
            .flatMap { chunk -> mediaListDao.getMediaEntriesByIds(chunk, type.name) }
            .associateBy { it.mediaId }
    }

    private suspend fun save(plan: MalImportPlan) {
        syncScheduler.prepare()
        if (plan.toInsert.isNotEmpty()) {
            mediaListDao.insertImportedEntries(plan.toInsert)
        }
    }

    private suspend fun completeMissingMalIds(type: MediaType) {
        try {
            if (mediaListDao.getEntriesWithoutMalId(type.name).isEmpty()) return
            backfillScheduler.completeMissing(type, timeoutMs = EXPORT_BACKFILL_TIMEOUT_MS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
    }

    private suspend fun hasSession(): Boolean = try {
        authRepository.getCurrentUserSync() != null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    private data class Lookups(
        val byMalId: Map<Int, LookupMedia>,
        val byAniListId: Map<Int, LookupMedia>
    )

    private companion object {
        const val EXPORT_BACKFILL_TIMEOUT_MS = 8_000L
        const val EXISTING_QUERY_CHUNK = 500
    }
}
