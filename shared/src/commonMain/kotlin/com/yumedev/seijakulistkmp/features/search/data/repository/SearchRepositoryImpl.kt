package com.yumedev.seijakulistkmp.features.search.data.repository

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.search.data.remote.MediaQueryParams
import com.yumedev.seijakulistkmp.features.search.data.remote.MediaSeasonParam
import com.yumedev.seijakulistkmp.features.search.data.remote.SearchRemoteDataSource
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.AnimeSeason
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSortOrder
import com.yumedev.seijakulistkmp.features.search.domain.model.QuickSearchKind
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.repository.SearchRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

class SearchRepositoryImpl(
    private val remote: SearchRemoteDataSource,
    private val now: () -> Instant = { Clock.System.now() },
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
    private val random: Random = Random.Default
) : SearchRepository {

    override suspend fun searchAll(
        query: String,
        filters: SearchFilters,
        perSection: Int,
        includeAdult: Boolean
    ): Result<UnifiedSearchResult> = runSafely {
        val result = remote.searchAll(query, filters, perSection, excludeAdult = !includeAdult)
        if (includeAdult) {
            result
        } else {
            result.copy(
                anime = result.anime.filterNot { it.isAdult },
                manga = result.manga.filterNot { it.isAdult }
            )
        }
    }

    override suspend fun searchMedia(
        request: SearchRequest,
        page: Int,
        includeAdult: Boolean
    ): Result<SearchPage<MediaSearchResult>> = runSafely {
        val excludeAdult = !includeAdult
        val result = when (request) {
            is SearchRequest.Text -> {
                val mediaType = when (request.scope) {
                    SearchScope.ANIME -> MediaType.ANIME
                    SearchScope.MANGA -> MediaType.MANGA
                    else -> throw IllegalArgumentException("Scope ${request.scope} is not a media scope")
                }
                remote.searchMedia(
                    MediaQueryParams(
                        mediaType = mediaType,
                        search = request.query,
                        filters = request.filters,
                        sort = listOf(MediaSortOrder.SEARCH_MATCH, MediaSortOrder.POPULARITY_DESC),
                        excludeAdult = excludeAdult
                    ),
                    page = page,
                    perPage = PAGE_SIZE
                )
            }
            is SearchRequest.Genres -> remote.searchMedia(
                MediaQueryParams(
                    mediaType = request.mediaType,
                    genres = request.genres,
                    tags = request.tags,
                    filters = request.filters,
                    sort = listOf(MediaSortOrder.TRENDING_DESC, MediaSortOrder.POPULARITY_DESC),
                    excludeAdult = excludeAdult
                ),
                page = page,
                perPage = PAGE_SIZE
            )
            is SearchRequest.MinEpisodes -> remote.searchMedia(
                MediaQueryParams(
                    mediaType = MediaType.ANIME,
                    minEpisodes = request.minEpisodes,
                    filters = request.filters,
                    sort = listOf(MediaSortOrder.POPULARITY_DESC, MediaSortOrder.SCORE_DESC),
                    excludeAdult = excludeAdult
                ),
                page = page,
                perPage = PAGE_SIZE
            )
            is SearchRequest.Quick -> quickSearch(request, page, excludeAdult)
        }
        if (includeAdult) result else result.copy(items = result.items.filterNot { it.isAdult })
    }

    override suspend fun searchCharacters(
        query: String,
        page: Int
    ): Result<SearchPage<CharacterSearchResult>> = runSafely {
        remote.searchCharacters(query, page, PAGE_SIZE)
    }

    override suspend fun getTrending(
        mediaType: MediaType,
        includeAdult: Boolean
    ): Result<TrendingResult> = runSafely {
        val result = remote.trending(mediaType, TRENDING_SIZE, excludeAdult = !includeAdult)
        if (includeAdult) result else result.copy(items = result.items.filterNot { it.isAdult })
    }

    private suspend fun quickSearch(
        request: SearchRequest.Quick,
        page: Int,
        excludeAdult: Boolean
    ): SearchPage<MediaSearchResult> = when (request.kind) {
        QuickSearchKind.CURRENT_SEASON -> {
            val (season, year) = currentSeason()
            remote.searchMedia(
                MediaQueryParams(
                    mediaType = MediaType.ANIME,
                    season = season,
                    seasonYear = year,
                    filters = request.filters,
                    sort = listOf(MediaSortOrder.POPULARITY_DESC),
                    excludeAdult = excludeAdult
                ),
                page = page,
                perPage = PAGE_SIZE
            )
        }
        QuickSearchKind.AIRING_TODAY -> {
            val (start, end) = todayRange()
            val result = remote.airingBetween(start, end, page, PAGE_SIZE)
            result.copy(
                items = result.items
                    .distinctBy { it.id }
                    .filter { it.matches(request.filters) }
            )
        }
        QuickSearchKind.TOP -> {
            val result = remote.searchMedia(
                MediaQueryParams(
                    mediaType = request.mediaType,
                    filters = request.filters,
                    sort = listOf(MediaSortOrder.SCORE_DESC),
                    excludeAdult = excludeAdult
                ),
                page = page,
                perPage = TOP_PAGE_SIZE
            )
            result.copy(hasNextPage = result.hasNextPage && page < TOP_LIMIT / TOP_PAGE_SIZE)
        }
        QuickSearchKind.RANDOM -> {
            val result = remote.searchMedia(
                MediaQueryParams(
                    mediaType = request.mediaType,
                    filters = request.filters,
                    sort = listOf(MediaSortOrder.POPULARITY_DESC),
                    excludeAdult = excludeAdult
                ),
                page = random.nextInt(1, RANDOM_MAX_PAGE + 1),
                perPage = PAGE_SIZE
            )
            result.copy(items = result.items.shuffled(random), page = page, hasNextPage = false)
        }
        QuickSearchKind.RELEASING -> remote.searchMedia(
            MediaQueryParams(
                mediaType = request.mediaType,
                filters = request.filters.copy(status = request.filters.status ?: RELEASING_STATUS),
                sort = listOf(MediaSortOrder.POPULARITY_DESC),
                excludeAdult = excludeAdult
            ),
            page = page,
            perPage = PAGE_SIZE
        )
        QuickSearchKind.POPULAR -> remote.searchMedia(
            MediaQueryParams(
                mediaType = request.mediaType,
                filters = request.filters,
                sort = listOf(MediaSortOrder.POPULARITY_DESC),
                excludeAdult = excludeAdult
            ),
            page = page,
            perPage = PAGE_SIZE
        )
    }

    private fun MediaSearchResult.matches(filters: SearchFilters): Boolean {
        val statusOk = filters.status == null || status == filters.status
        val formatOk = filters.format == null || format == filters.format
        val scoreOk = filters.minScore == null || (averageScore ?: 0) > filters.minScore
        return statusOk && formatOk && scoreOk
    }

    private fun currentSeason(): Pair<MediaSeasonParam, Int> {
        val date = now().toLocalDateTime(timeZone())
        val season = when (AnimeSeason.fromMonth(date.monthNumber)) {
            AnimeSeason.WINTER -> MediaSeasonParam.WINTER
            AnimeSeason.SPRING -> MediaSeasonParam.SPRING
            AnimeSeason.SUMMER -> MediaSeasonParam.SUMMER
            AnimeSeason.FALL -> MediaSeasonParam.FALL
        }
        return season to date.year
    }

    private fun todayRange(): Pair<Int, Int> {
        val zone = timeZone()
        val date = now().toLocalDateTime(zone)
        val start = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, 0, 0, 0)
            .toInstant(zone).epochSeconds.toInt()
        val end = LocalDateTime(date.year, date.monthNumber, date.dayOfMonth, 23, 59, 59)
            .toInstant(zone).epochSeconds.toInt()
        return start to end
    }

    private inline fun <T> runSafely(block: () -> T): Result<T> = try {
        Result.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Failure(e)
    }

    companion object {
        const val PAGE_SIZE = 30
        const val TOP_PAGE_SIZE = 50
        const val TOP_LIMIT = 100
        const val TRENDING_SIZE = 10
        const val RANDOM_MAX_PAGE = 20
        const val RELEASING_STATUS = "RELEASING"
    }
}
