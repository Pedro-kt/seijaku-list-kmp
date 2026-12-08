package com.yumedev.seijakulistkmp.features.achievements.data

import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.listEntry
import kotlin.test.Test
import kotlin.test.assertEquals

class MetricsCalculatorTest {

    private fun compute(vararg entries: com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity) =
        MetricsCalculator.compute("user", entries.toList(), favoriteEpisodesCount = 0)

    @Test
    fun `dropped entry with finish date is not completed`() {
        val metrics = compute(
            listEntry(1, status = "DROPPED", finishDate = "2024-01-01"),
            listEntry(2, status = "COMPLETED")
        )
        assertEquals(1, metrics.completedCount)
        assertEquals(1, metrics.animeCompleted)
    }

    @Test
    fun `long series thresholds match the achievement text`() {
        val metrics = compute(
            listEntry(1, status = "COMPLETED", totalEpisodes = 49),
            listEntry(2, status = "COMPLETED", totalEpisodes = 50),
            listEntry(3, status = "COMPLETED", totalEpisodes = 100),
            listEntry(4, status = "CURRENT", totalEpisodes = 500)
        )
        assertEquals(2, metrics.completedLongSeries)
        assertEquals(1, metrics.completedVeryLongSeries)
    }

    @Test
    fun `marathon metrics come from the list`() {
        val metrics = compute(
            listEntry(1, progress = 1),
            listEntry(2, mediaType = "MANGA", progress = 20)
        )
        assertEquals(1, metrics.episodesWatched)
        assertEquals(24, metrics.minutesWatched)
        assertEquals(20, metrics.chaptersRead)
    }

    @Test
    fun `only raw formats are counted`() {
        val metrics = compute(
            listEntry(1, format = "MOVIE"),
            listEntry(2, format = "Película"),
            listEntry(3, format = "MOVIE"),
            listEntry(4, format = "TV")
        )
        assertEquals(setOf("MOVIE", "TV"), metrics.uniqueFormats)
    }

    @Test
    fun `invalid genre json is ignored`() {
        val metrics = compute(
            listEntry(1, genres = """["Action","Drama"]"""),
            listEntry(2, genres = "not json"),
            listEntry(3, genres = """["Drama"]""")
        )
        assertEquals(setOf("Action", "Drama"), metrics.uniqueGenres)
    }

    @Test
    fun `studio completions count completed titles per studio`() {
        val metrics = compute(
            listEntry(1, status = "COMPLETED", studios = """["Madhouse"]"""),
            listEntry(2, status = "COMPLETED", studios = """["Madhouse","Bones"]"""),
            listEntry(3, status = "COMPLETED", studios = """["Madhouse"]"""),
            listEntry(4, status = "CURRENT", studios = """["Bones"]""")
        )
        assertEquals(3, metrics.studioCompletions["Madhouse"])
        assertEquals(1, metrics.studioCompletions["Bones"])
    }

    @Test
    fun `media ids include every entry`() {
        val metrics = compute(listEntry(5680), listEntry(1))
        assertEquals(setOf(5680, 1), metrics.mediaIds)
    }
}
