package com.yumedev.seijakulistkmp.features.tracking

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.scrollbarLabel
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals

class ScrollbarLabelTest {

    private val englishMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val spanishMonths = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    private fun entry(
        title: String? = "Frieren",
        mediaType: MediaType = MediaType.ANIME,
        progress: Int = 0,
        totalEpisodes: Int? = null,
        totalChapters: Int? = null,
        score: Float? = null,
        updatedAt: Long = 0,
    ) = MediaListEntry(
        id = 1,
        mediaId = 1,
        mediaType = mediaType,
        status = MediaListStatus.CURRENT,
        progress = progress,
        progressVolumes = null,
        repeatCount = 0,
        score = score,
        startDate = null,
        finishDate = null,
        notes = null,
        priority = MediaListPriority.MEDIUM,
        createdAt = 0,
        updatedAt = updatedAt,
        mediaInfo = title?.let {
            CachedMediaInfo(
                title = it,
                coverImage = null,
                totalEpisodes = totalEpisodes,
                totalChapters = totalChapters,
                totalVolumes = null
            )
        }
    )

    private fun label(entry: MediaListEntry, sort: MediaListSortOption, months: List<String> = englishMonths) =
        scrollbarLabel(entry, sort, months, TimeZone.UTC)

    @Test
    fun titleSortShowsTheUppercaseInitial() {
        assertEquals("F", label(entry(title = "frieren"), MediaListSortOption.TITLE))
        assertEquals("S", label(entry(title = "  Steins;Gate"), MediaListSortOption.TITLE))
    }

    @Test
    fun titlesStartingWithANonLetterAreGrouped() {
        assertEquals("#", label(entry(title = "86 Eighty-Six"), MediaListSortOption.TITLE))
    }

    @Test
    fun missingTitleShowsADash() {
        assertEquals("–", label(entry(title = null), MediaListSortOption.TITLE))
        assertEquals("–", label(entry(title = "   "), MediaListSortOption.TITLE))
    }

    @Test
    fun scoreSortShowsTheScore() {
        assertEquals("8.5", label(entry(score = 8.5f), MediaListSortOption.SCORE))
        assertEquals("9", label(entry(score = 9f), MediaListSortOption.SCORE))
        assertEquals("85", label(entry(score = 85f), MediaListSortOption.SCORE))
    }

    @Test
    fun unscoredEntriesShowADash() {
        assertEquals("–", label(entry(score = null), MediaListSortOption.SCORE))
        assertEquals("–", label(entry(score = 0f), MediaListSortOption.SCORE))
    }

    @Test
    fun progressSortShowsEpisodesForAnime() {
        assertEquals("12/24", label(entry(progress = 12, totalEpisodes = 24), MediaListSortOption.PROGRESS))
    }

    @Test
    fun progressSortShowsChaptersForManga() {
        val manga = entry(mediaType = MediaType.MANGA, progress = 40, totalEpisodes = 3, totalChapters = 120)

        assertEquals("40/120", label(manga, MediaListSortOption.PROGRESS))
    }

    @Test
    fun unknownTotalShowsAQuestionMark() {
        assertEquals("5/?", label(entry(progress = 5, totalEpisodes = null), MediaListSortOption.PROGRESS))
        assertEquals("5/?", label(entry(progress = 5, totalEpisodes = 0), MediaListSortOption.PROGRESS))
        assertEquals("5/?", label(entry(title = null, progress = 5), MediaListSortOption.PROGRESS))
    }

    @Test
    fun updatedSortShowsShortMonthAndYear() {
        val december = LocalDateTime(2026, 12, 9, 10, 0).toInstant(TimeZone.UTC).toEpochMilliseconds()

        assertEquals("Dec 2026", label(entry(updatedAt = december), MediaListSortOption.UPDATED_AT))
        assertEquals("Dic 2026", label(entry(updatedAt = december), MediaListSortOption.UPDATED_AT, spanishMonths))
    }
}
