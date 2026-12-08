package com.yumedev.seijakulistkmp.features.search

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.search.data.repository.SearchRepositoryImpl
import com.yumedev.seijakulistkmp.features.search.domain.model.AnimeSeason
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSortOrder
import com.yumedev.seijakulistkmp.features.search.domain.model.QuickSearchKind
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SearchRepositoryImplTest {

    private val remote = FakeSearchRemoteDataSource()
    private val repository = SearchRepositoryImpl(remote)

    @Test
    fun topStopsAfterOneHundredResults() = runTest {
        val first = repository.searchMedia(SearchRequest.Quick(QuickSearchKind.TOP, MediaType.ANIME), 1, false)
        val second = repository.searchMedia(SearchRequest.Quick(QuickSearchKind.TOP, MediaType.ANIME), 2, false)

        assertTrue((first as Result.Success).data.hasNextPage)
        assertFalse((second as Result.Success).data.hasNextPage)
        assertEquals(listOf(50, 50), remote.mediaCalls.map { it.third })
        assertEquals(listOf(MediaSortOrder.SCORE_DESC), remote.mediaCalls.first().first.sort)
    }

    @Test
    fun textSearchSortsByMatchThenPopularity() = runTest {
        repository.searchMedia(SearchRequest.Text("one piece", SearchScope.MANGA), 1, false)

        val params = remote.mediaCalls.single().first
        assertEquals(MediaType.MANGA, params.mediaType)
        assertEquals("one piece", params.search)
        assertEquals(listOf(MediaSortOrder.SEARCH_MATCH, MediaSortOrder.POPULARITY_DESC), params.sort)
    }

    @Test
    fun genreSearchUsesSelectedMediaTypeAndFilters() = runTest {
        val filters = SearchFilters(status = "FINISHED")
        repository.searchMedia(
            SearchRequest.Genres(listOf("Romance"), emptyList(), MediaType.MANGA, filters),
            1,
            false
        )

        val params = remote.mediaCalls.single().first
        assertEquals(MediaType.MANGA, params.mediaType)
        assertEquals(listOf("Romance"), params.genres)
        assertEquals(filters, params.filters)
        assertTrue(params.excludeAdult)
    }

    @Test
    fun adultResultsAreRemovedWhenNotAllowed() = runTest {
        remote.mediaPage = { page -> SearchPage(listOf(media(1), media(2, isAdult = true)), page, false) }

        val result = repository.searchMedia(SearchRequest.Text("x", SearchScope.ANIME), 1, includeAdult = false)

        assertEquals(listOf(1), (result as Result.Success).data.items.map { it.id })
    }

    @Test
    fun airingTodayAppliesFiltersAndRemovesDuplicates() = runTest {
        remote.airingPage = SearchPage(
            items = listOf(
                media(1, status = "RELEASING"),
                media(1, status = "RELEASING"),
                media(2, status = "FINISHED")
            ),
            page = 1,
            hasNextPage = false
        )

        val result = repository.searchMedia(
            SearchRequest.Quick(QuickSearchKind.AIRING_TODAY, MediaType.ANIME, SearchFilters(status = "RELEASING")),
            1,
            false
        )

        assertEquals(listOf(1), (result as Result.Success).data.items.map { it.id })
    }

    @Test
    fun publishingQuickActionSearchesReleasingMangaByPopularity() = runTest {
        repository.searchMedia(SearchRequest.Quick(QuickSearchKind.RELEASING, MediaType.MANGA), 1, false)

        val params = remote.mediaCalls.single().first
        assertEquals(MediaType.MANGA, params.mediaType)
        assertEquals("RELEASING", params.filters.status)
        assertEquals(listOf(MediaSortOrder.POPULARITY_DESC), params.sort)
    }

    @Test
    fun seasonFollowsTheMonth() {
        assertEquals(AnimeSeason.WINTER, AnimeSeason.fromMonth(1))
        assertEquals(AnimeSeason.SPRING, AnimeSeason.fromMonth(6))
        assertEquals(AnimeSeason.SUMMER, AnimeSeason.fromMonth(7))
        assertEquals(AnimeSeason.FALL, AnimeSeason.fromMonth(12))
    }

    @Test
    fun characterScopeIsNotAMediaSearch() = runTest {
        val result = repository.searchMedia(SearchRequest.Text("gojo", SearchScope.CHARACTERS), 1, false)

        assertTrue(result is Result.Failure)
    }
}
