package com.yumedev.seijakulistkmp.features.profile.data

import com.yumedev.seijakulistkmp.features.profile.data.statistics.ListStatistics
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import kotlin.test.Test
import kotlin.test.assertEquals

class ListStatisticsTest {

    private fun anime(progress: Int, score: Float? = null) = MediaListEntryEntity(
        mediaId = progress + 1000,
        mediaType = "ANIME",
        status = "CURRENT",
        progress = progress,
        score = score
    )

    private fun manga(
        progress: Int,
        progressVolumes: Int? = null,
        totalChapters: Int? = null,
        totalVolumes: Int? = null
    ) = MediaListEntryEntity(
        mediaId = progress + 2000,
        mediaType = "MANGA",
        status = "CURRENT",
        progress = progress,
        progressVolumes = progressVolumes,
        mediaTotalChapters = totalChapters,
        mediaTotalVolumes = totalVolumes
    )

    @Test
    fun `episodes and minutes come from anime progress`() {
        val stats = ListStatistics.from(listOf(anime(10), anime(2)))
        assertEquals(2, stats.animeCount)
        assertEquals(12, stats.episodesWatched)
        assertEquals(12 * 24, stats.minutesWatched)
    }

    @Test
    fun `chapters come from manga progress`() {
        val stats = ListStatistics.from(listOf(manga(30), manga(5)))
        assertEquals(35, stats.chaptersRead)
    }

    @Test
    fun `explicit volumes are used when positive`() {
        val stats = ListStatistics.from(listOf(manga(50, progressVolumes = 4, totalChapters = 100, totalVolumes = 10)))
        assertEquals(4, stats.volumesRead)
    }

    @Test
    fun `zero volumes are treated as unknown and estimated`() {
        val stats = ListStatistics.from(listOf(manga(50, progressVolumes = 0, totalChapters = 100, totalVolumes = 10)))
        assertEquals(5, stats.volumesRead)
    }

    @Test
    fun `volumes are zero without totals`() {
        val stats = ListStatistics.from(listOf(manga(50, progressVolumes = null)))
        assertEquals(0, stats.volumesRead)
    }

    @Test
    fun `empty list gives zeros`() {
        val stats = ListStatistics.from(emptyList())
        assertEquals(0, stats.episodesWatched)
        assertEquals(0.0, stats.animeMeanScore)
        assertEquals(0, stats.volumesRead)
    }
}
