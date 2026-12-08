package com.yumedev.seijakulistkmp.features.tracking.data.remote

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.ApolloOfflineException
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.data.remote.graphql.GetMediaBatchQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.GetNextAiringEpisodesQuery
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaType as GraphQLMediaType
import com.yumedev.seijakulistkmp.features.schedule.data.remote.NextAiringRemoteDataSource

class AniListMediaLookupDataSource(
    private val apolloClient: ApolloClient
) : NextAiringRemoteDataSource {

    private val mutex = Mutex()

    suspend fun findByMalIds(
        malIds: List<Int>,
        type: MediaType,
        onBatchDone: suspend (done: Int, total: Int) -> Unit = { _, _ -> }
    ): List<LookupMedia> = lookup(malIds, type, byMalId = true, onBatchDone = onBatchDone)

    suspend fun findByIds(
        ids: List<Int>,
        type: MediaType,
        onBatchDone: suspend (done: Int, total: Int) -> Unit = { _, _ -> }
    ): List<LookupMedia> = lookup(ids, type, byMalId = false, onBatchDone = onBatchDone)

    override suspend fun findNextAiring(ids: List<Int>): List<RemoteNextAiring> {
        val distinctIds = ids.distinct()
        if (distinctIds.isEmpty()) return emptyList()

        return distinctIds.chunked(BATCH_SIZE).flatMap { chunk -> fetchNextAiringChunk(chunk) }
    }

    private suspend fun fetchNextAiringChunk(chunk: List<Int>): List<RemoteNextAiring> {
        val results = mutableListOf<RemoteNextAiring>()
        var page = 1
        var hasNextPage: Boolean
        do {
            val query = GetNextAiringEpisodesQuery(
                ids = Optional.present(chunk),
                page = Optional.present(page)
            )
            val data = executeWithRetry(query)
            val media = data.Page?.media?.filterNotNull().orEmpty()
            results += media.map { item ->
                RemoteNextAiring(
                    mediaId = item.id,
                    episode = item.nextAiringEpisode?.episode,
                    airingAt = item.nextAiringEpisode?.airingAt?.toLong()
                )
            }
            hasNextPage = data.Page?.pageInfo?.hasNextPage == true && media.isNotEmpty()
            page++
        } while (hasNextPage)
        return results
    }

    private suspend fun lookup(
        ids: List<Int>,
        type: MediaType,
        byMalId: Boolean,
        onBatchDone: suspend (done: Int, total: Int) -> Unit
    ): List<LookupMedia> {
        val distinctIds = ids.distinct()
        if (distinctIds.isEmpty()) return emptyList()

        val results = mutableListOf<LookupMedia>()
        var done = 0
        distinctIds.chunked(BATCH_SIZE).forEach { chunk ->
            results += fetchChunk(chunk, type, byMalId)
            done += chunk.size
            onBatchDone(done, distinctIds.size)
        }
        return results
    }

    private suspend fun fetchChunk(
        chunk: List<Int>,
        type: MediaType,
        byMalId: Boolean
    ): List<LookupMedia> {
        val results = mutableListOf<LookupMedia>()
        var page = 1
        var hasNextPage: Boolean
        do {
            val query = GetMediaBatchQuery(
                ids = if (byMalId) Optional.absent() else Optional.present(chunk),
                malIds = if (byMalId) Optional.present(chunk) else Optional.absent(),
                type = Optional.present(type.toGraphQLType()),
                page = Optional.present(page)
            )
            val data = executeWithRetry(query)
            val media = data.Page?.media?.filterNotNull().orEmpty()
            results += media.map { it.toLookupMedia(type) }
            hasNextPage = data.Page?.pageInfo?.hasNextPage == true && media.isNotEmpty()
            page++
        } while (hasNextPage)
        return results
    }

    private suspend fun <D : Query.Data> executeWithRetry(query: Query<D>): D =
        mutex.withLock {
            repeat(RateLimitPolicy.MAX_RETRIES + 1) { attempt ->
                when (val outcome = executeOnce(query)) {
                    is QueryOutcome.Success -> return@withLock outcome.data
                    is QueryOutcome.RateLimited -> {
                        if (attempt < RateLimitPolicy.MAX_RETRIES) {
                            delay(RateLimitPolicy.retryDelayMs(outcome.retryAfter))
                        }
                    }
                }
            }
            throw AniListRateLimitedException()
        }

    private suspend fun <D : Query.Data> executeOnce(query: Query<D>): QueryOutcome<D> {
        val response = try {
            apolloClient.query(query).execute()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApolloException) {
            return handleException(e)
        }

        response.exception?.let { return handleException(it) }

        val errors = response.errors.orEmpty()
        if (errors.any { it.statusCode() == HTTP_TOO_MANY_REQUESTS }) {
            return QueryOutcome.RateLimited(retryAfter = null)
        }
        errors.firstOrNull()?.let { error ->
            throw AniListLookupException(error.message)
        }

        val data = response.data ?: throw AniListLookupException("No data returned from ${query.name()}")
        return QueryOutcome.Success(data)
    }

    private fun handleException(exception: ApolloException): QueryOutcome<Nothing> {
        when (exception) {
            is ApolloHttpException -> {
                if (exception.statusCode == HTTP_TOO_MANY_REQUESTS) {
                    val retryAfter = exception.headers
                        .firstOrNull { it.name.equals(RETRY_AFTER_HEADER, ignoreCase = true) }
                        ?.value
                    return QueryOutcome.RateLimited(retryAfter)
                }
                throw AniListLookupException("HTTP ${exception.statusCode}: ${exception.message}")
            }
            is ApolloNetworkException, is ApolloOfflineException -> throw AniListNetworkException(exception)
            else -> throw AniListLookupException(exception.message ?: "Unknown AniList error")
        }
    }

    private fun Error.statusCode(): Int? {
        val raw = extensions?.get(STATUS_KEY) ?: nonStandardFields?.get(STATUS_KEY)
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.toIntOrNull()
            else -> null
        }
    }

    private fun MediaType.toGraphQLType(): GraphQLMediaType = when (this) {
        MediaType.ANIME -> GraphQLMediaType.ANIME
        MediaType.MANGA -> GraphQLMediaType.MANGA
    }

    private sealed interface QueryOutcome<out D> {
        data class Success<D>(val data: D) : QueryOutcome<D>
        data class RateLimited(val retryAfter: String?) : QueryOutcome<Nothing>
    }

    private companion object {
        const val BATCH_SIZE = 50
        const val HTTP_TOO_MANY_REQUESTS = 429
        const val RETRY_AFTER_HEADER = "Retry-After"
        const val STATUS_KEY = "status"
    }
}

data class RemoteNextAiring(
    val mediaId: Int,
    val episode: Int?,
    val airingAt: Long?
)
