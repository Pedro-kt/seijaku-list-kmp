package com.yumedev.seijakulistkmp.features.detail.data

import com.yumedev.seijakulistkmp.features.detail.data.mapper.ExternalLinkInput
import com.yumedev.seijakulistkmp.features.detail.data.mapper.MediaDetailCommonMapper
import com.yumedev.seijakulistkmp.features.detail.data.mapper.RankingInput
import com.yumedev.seijakulistkmp.features.detail.data.mapper.RecommendationInput
import com.yumedev.seijakulistkmp.features.detail.data.mapper.RelationInput
import com.yumedev.seijakulistkmp.features.detail.data.mapper.TagInput
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaPeriodRanking
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MediaDetailCommonMapperTest {

    @Test
    fun displayTitlePrefersEnglishThenRomajiThenNative() {
        assertEquals("English", MediaDetailCommonMapper.displayTitle("English", "Romaji", "Native"))
        assertEquals("Romaji", MediaDetailCommonMapper.displayTitle(" ", "Romaji", "Native"))
        assertEquals("Native", MediaDetailCommonMapper.displayTitle(null, null, "Native"))
        assertNull(MediaDetailCommonMapper.displayTitle(null, null, null))
    }

    @Test
    fun coverColorIsNormalized() {
        assertEquals("#E4A15D", MediaDetailCommonMapper.coverColor("#e4a15d"))
        assertEquals("#E4A15D", MediaDetailCommonMapper.coverColor("e4a15d"))
        assertNull(MediaDetailCommonMapper.coverColor("#fff"))
        assertNull(MediaDetailCommonMapper.coverColor(null))
    }

    @Test
    fun rankingsSplitAllTimeAndPeriod() {
        val summary = MediaDetailCommonMapper.rankings(
            listOf(
                RankingInput(rank = 120, type = "RATED", allTime = true, season = null, year = null),
                RankingInput(rank = 40, type = "POPULAR", allTime = true, season = null, year = null),
                RankingInput(rank = 2, type = "POPULAR", allTime = false, season = "WINTER", year = 2024),
                RankingInput(rank = 5, type = "RATED", allTime = false, season = null, year = 2024),
                RankingInput(rank = 3, type = "RATED", allTime = false, season = "WINTER", year = 2024)
            )
        )
        assertEquals(120, summary.rated)
        assertEquals(40, summary.popular)
        assertEquals(MediaPeriodRanking(rank = 3, type = "RATED", season = "WINTER", year = 2024), summary.period)
    }

    @Test
    fun periodRankingFallsBackToPopular() {
        val summary = MediaDetailCommonMapper.rankings(
            listOf(RankingInput(rank = 8, type = "POPULAR", allTime = false, season = null, year = 2023))
        )
        assertNull(summary.rated)
        assertEquals(MediaPeriodRanking(rank = 8, type = "POPULAR", season = null, year = 2023), summary.period)
    }

    @Test
    fun tagsDropAdultMarkSpoilersAndSortByRank() {
        val tags = MediaDetailCommonMapper.tags(
            listOf(
                TagInput("Time Skip", 60, isMediaSpoiler = true, isGeneralSpoiler = false, isAdult = false),
                TagInput("Ecchi", 90, isMediaSpoiler = false, isGeneralSpoiler = false, isAdult = true),
                TagInput("Male Protagonist", 95, isMediaSpoiler = false, isGeneralSpoiler = false, isAdult = false),
                TagInput("Tragedy", 70, isMediaSpoiler = false, isGeneralSpoiler = true, isAdult = false)
            )
        )
        assertEquals(listOf("Male Protagonist", "Tragedy", "Time Skip"), tags.map { it.name })
        assertEquals(listOf(false, true, true), tags.map { it.isSpoiler })
    }

    @Test
    fun demographicNeedsHighRank() {
        val inputs = listOf(
            TagInput("Seinen", 50, false, false, false),
            TagInput("Shounen", 85, false, false, false)
        )
        assertEquals("Shounen", MediaDetailCommonMapper.demographic(inputs))
        assertNull(MediaDetailCommonMapper.demographic(inputs.take(1)))
    }

    @Test
    fun relationsAreOrderedAndFiltered() {
        val relations = MediaDetailCommonMapper.relations(
            listOf(
                relation(1, "ADAPTATION", type = "MANGA"),
                relation(2, "SEQUEL"),
                relation(3, "PREQUEL"),
                relation(4, "OTHER"),
                relation(5, "SEQUEL", type = "NOVEL"),
                relation(99, "SEQUEL"),
                relation(6, "SIDE_STORY", english = null, romaji = null)
            ),
            selfId = 99
        )
        assertEquals(listOf(3, 2, 1, 4), relations.map { it.id })
        assertEquals(MediaType.MANGA, relations.first { it.id == 1 }.type)
        assertEquals("English 3", relations.first().title)
    }

    @Test
    fun recommendationsSkipSelfAndDuplicates() {
        val recommendations = MediaDetailCommonMapper.recommendations(
            listOf(
                RecommendationInput(10, "ANIME", null, "Romaji 10", null, "medium10", "TV"),
                RecommendationInput(10, "ANIME", null, "Romaji 10", null, "medium10", "TV"),
                RecommendationInput(7, "ANIME", "Self", null, null, null, "TV"),
                RecommendationInput(11, null, "No type", null, null, null, null)
            ),
            selfId = 7
        )
        assertEquals(listOf(10), recommendations.map { it.id })
        assertEquals("Romaji 10", recommendations.first().title)
        assertEquals("medium10", recommendations.first().coverImageUrl)
    }

    @Test
    fun externalLinksDropDisabledAndIncomplete() {
        val links = MediaDetailCommonMapper.externalLinks(
            listOf(
                link(1, url = "https://a", site = "A", color = "#123abc"),
                link(2, url = "https://b", site = "B", disabled = true),
                link(3, url = null, site = "C"),
                link(4, url = "https://d", site = null)
            )
        )
        assertEquals(listOf(1), links.map { it.id })
        assertEquals("#123ABC", links.first().color)
    }

    @Test
    fun emptyInputsGiveEmptyResults() {
        assertTrue(MediaDetailCommonMapper.tags(emptyList()).isEmpty())
        assertTrue(MediaDetailCommonMapper.relations(emptyList(), 1).isEmpty())
        assertNull(MediaDetailCommonMapper.rankings(emptyList()).period)
    }

    private fun relation(
        id: Int,
        relationType: String,
        type: String = "ANIME",
        english: String? = "English $id",
        romaji: String? = "Romaji $id"
    ) = RelationInput(
        id = id,
        type = type,
        titleEnglish = english,
        titleRomaji = romaji,
        coverLarge = "large$id",
        coverMedium = "medium$id",
        format = "TV",
        status = "FINISHED",
        relationType = relationType
    )

    private fun link(
        id: Int,
        url: String?,
        site: String?,
        color: String? = null,
        disabled: Boolean = false
    ) = ExternalLinkInput(
        id = id,
        url = url,
        site = site,
        siteId = null,
        type = "STREAMING",
        language = null,
        color = color,
        icon = null,
        notes = null,
        isDisabled = disabled
    )
}
