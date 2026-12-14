package com.yumedev.seijakulistkmp.features.search

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.util.MediaStringFormatter
import com.yumedev.seijakulistkmp.features.search.data.remote.MediaQueryParams
import com.yumedev.seijakulistkmp.features.search.data.remote.SearchRemoteDataSource
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.repository.RecentSearchRepository
import com.yumedev.seijakulistkmp.features.search.domain.repository.SearchRepository
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListController
import com.yumedev.seijakulistkmp.features.search.presentation.common.AddToListUiState
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.settings.domain.model.LanguageMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.settings.domain.repository.SettingsRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCardType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

internal fun media(
    id: Int,
    mediaType: MediaType = MediaType.ANIME,
    isAdult: Boolean = false,
    status: String? = null,
    format: String? = null,
    averageScore: Int? = null
) = MediaSearchResult(
    id = id,
    idMal = null,
    mediaType = mediaType,
    title = "Title $id",
    nativeTitle = null,
    coverUrl = "",
    averageScore = averageScore,
    year = 2024,
    format = format,
    status = status,
    episodes = null,
    chapters = null,
    volumes = null,
    genres = emptyList(),
    isAdult = isAdult
)

internal fun character(id: Int) = CharacterSearchResult(
    id = id,
    name = "Character $id",
    nativeName = null,
    imageUrl = "",
    appearances = emptyList()
)

internal class FakeSearchRemoteDataSource : SearchRemoteDataSource {
    val mediaCalls = mutableListOf<Triple<MediaQueryParams, Int, Int>>()
    var mediaPage: (page: Int) -> SearchPage<MediaSearchResult> = { page ->
        SearchPage(items = listOf(media(page)), page = page, hasNextPage = true)
    }
    var airingPage: SearchPage<MediaSearchResult> = SearchPage(emptyList(), 1, false)
    var unified: UnifiedSearchResult = UnifiedSearchResult(
        anime = emptyList(), manga = emptyList(), characters = emptyList(),
        hasMoreAnime = false, hasMoreManga = false, hasMoreCharacters = false
    )

    override suspend fun searchMedia(params: MediaQueryParams, page: Int, perPage: Int): SearchPage<MediaSearchResult> {
        mediaCalls += Triple(params, page, perPage)
        return mediaPage(page)
    }

    override suspend fun searchAll(
        query: String,
        filters: SearchFilters,
        perSection: Int,
        excludeAdult: Boolean
    ): UnifiedSearchResult = unified

    override suspend fun searchCharacters(query: String, page: Int, perPage: Int): SearchPage<CharacterSearchResult> =
        SearchPage(items = listOf(character(page)), page = page, hasNextPage = false)

    override suspend fun airingBetween(
        startEpochSeconds: Int,
        endEpochSeconds: Int,
        page: Int,
        perPage: Int
    ): SearchPage<MediaSearchResult> = airingPage

    override suspend fun trending(mediaType: MediaType, perPage: Int, excludeAdult: Boolean): TrendingResult =
        TrendingResult(emptyList(), fromCache = false)
}

internal class FakeSearchRepository : SearchRepository {
    val requests = mutableListOf<SearchRequest>()
    val allQueries = mutableListOf<String>()
    var delayFor: (String) -> Long = { 0L }
    var failNext = false

    override suspend fun searchAll(
        query: String,
        filters: SearchFilters,
        perSection: Int,
        includeAdult: Boolean
    ): Result<UnifiedSearchResult> {
        allQueries += query
        delay(delayFor(query))
        if (failNext) {
            failNext = false
            return Result.Failure(IllegalStateException("boom"))
        }
        return Result.Success(
            UnifiedSearchResult(
                anime = listOf(media(query.length).copy(title = query)),
                manga = emptyList(),
                characters = emptyList(),
                hasMoreAnime = false,
                hasMoreManga = false,
                hasMoreCharacters = false
            )
        )
    }

    override suspend fun searchMedia(
        request: SearchRequest,
        page: Int,
        includeAdult: Boolean
    ): Result<SearchPage<MediaSearchResult>> {
        requests += request
        val query = (request as? SearchRequest.Text)?.query.orEmpty()
        delay(delayFor(query))
        if (failNext) {
            failNext = false
            return Result.Failure(IllegalStateException("boom"))
        }
        return Result.Success(SearchPage(items = listOf(media(page).copy(title = query)), page = page, hasNextPage = false))
    }

    override suspend fun searchCharacters(query: String, page: Int): Result<SearchPage<CharacterSearchResult>> {
        requests += SearchRequest.Text(query, SearchScope.CHARACTERS)
        return Result.Success(SearchPage(items = listOf(character(1)), page = page, hasNextPage = false))
    }

    override suspend fun getTrending(mediaType: MediaType, includeAdult: Boolean): Result<TrendingResult> =
        Result.Success(TrendingResult(emptyList(), fromCache = false))
}

internal class FakeSettingsRepository : SettingsRepository {
    override fun getThemeMode(): Flow<ThemeMode> = flowOf(ThemeMode.SYSTEM)
    override suspend fun setThemeMode(themeMode: ThemeMode) = Unit
    override fun getThemeVariant(): Flow<ThemeVariant> = flowOf(ThemeVariant.SUMI)
    override suspend fun setThemeVariant(themeVariant: ThemeVariant) = Unit
    override fun getLanguageMode(): Flow<LanguageMode> = flowOf(LanguageMode.SYSTEM)
    override suspend fun setLanguageMode(languageMode: LanguageMode) = Unit
    override fun getSfwMode(): Flow<Boolean> = flowOf(true)
    override suspend fun setSfwMode(enabled: Boolean) = Unit
    override fun getCardType(): Flow<MediaListCardType> = flowOf(MediaListCardType.Compact)
    override suspend fun setCardType(cardType: MediaListCardType) = Unit
    override fun getAiringNotifications(): Flow<Boolean> = flowOf(false)
    override suspend fun setAiringNotifications(enabled: Boolean) = Unit
    override fun getHapticsEnabled(): Flow<Boolean> = flowOf(true)
    override suspend fun setHapticsEnabled(enabled: Boolean) = Unit
}

internal class FakeRecentSearchRepository : RecentSearchRepository {
    private val _recent = MutableStateFlow<List<RecentSearch>>(emptyList())
    override val recentSearches: StateFlow<List<RecentSearch>> = _recent

    override fun addRecentSearch(query: String, scope: SearchScope, timestamp: Long) {
        _recent.value = listOf(RecentSearch(timestamp, query, scope, timestamp)) +
            _recent.value.filterNot { it.scope == scope && it.query.equals(query, ignoreCase = true) }
    }

    override fun removeRecentSearch(searchId: Long) {
        _recent.value = _recent.value.filterNot { it.id == searchId }
    }

    override fun clearAllRecentSearches() {
        _recent.value = emptyList()
    }
}

internal class FakeAddToListController : AddToListController {
    override val state: StateFlow<AddToListUiState> = MutableStateFlow(AddToListUiState())
    override fun open(scope: CoroutineScope, item: MediaResultUi) = Unit
    override fun dismiss() = Unit
    override fun consumeEvent() = Unit
    override fun save(
        scope: CoroutineScope,
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) = Unit
}

internal class FakeFormatter : MediaStringFormatter {
    override suspend fun formatMediaFormat(format: String?): String? = format
    override suspend fun formatEpisodes(episodes: Int?): String? = episodes?.toString()
    override suspend fun formatChapters(chapters: Int?): String? = chapters?.toString()
    override suspend fun formatVolumes(volumes: Int?): String? = volumes?.toString()
    override fun formatRating(averageScore: Int?): String? = averageScore?.toString()
    override suspend fun formatStatus(status: String?, isManga: Boolean): String? = status
    override suspend fun buildAnimeMetadata(seasonYear: Int?, format: String?, episodes: Int?): String = ""
    override suspend fun buildMangaMetadata(startYear: Int?, format: String?, chapters: Int?, volumes: Int?): String = ""
    override suspend fun getUnknownString(): String = "Unknown"
}
