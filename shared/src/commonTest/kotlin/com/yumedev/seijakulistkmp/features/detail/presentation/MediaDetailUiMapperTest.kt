package com.yumedev.seijakulistkmp.features.detail.presentation

import androidx.compose.ui.graphics.Color
import com.yumedev.seijakulistkmp.features.detail.domain.model.Episode
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaRelation
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaPeriodRanking
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaTag
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.mapper.toUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.model.DetailStrings
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaCardBadgeTone
import com.yumedev.seijakulistkmp.features.detail.presentation.model.TagUiModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MediaDetailUiMapperTest {

    private val strings = DetailStrings(
        statusFinished = "Finished",
        statusAiring = "Airing",
        statusNotYetAired = "Not yet aired",
        statusCancelled = "Cancelled",
        statusHiatus = "Hiatus",
        statusPublishing = "Publishing",
        statusNotYetReleased = "Not yet released",
        formatLabels = mapOf("TV" to "TV", "MANGA" to "Manga"),
        seasonLabels = mapOf("SPRING" to "Spring"),
        favouritesLabel = "favorites",
        periodRankRated = "#%1\$d highest rated of %2\$s",
        periodRankPopular = "#%1\$d most popular of %2\$s",
        characterRoleMain = "Main",
        characterRoleSupporting = "Supporting",
        infoFormat = "Format",
        infoVolumes = "Volumes",
        infoChapters = "Chapters",
        infoEpisodes = "Episodes",
        infoDuration = "Duration",
        durationMinutes = "%1\$d min",
        infoStartDate = "Start",
        infoEndDate = "End",
        infoSeason = "Season",
        infoSource = "Source",
        infoCountry = "Country",
        sourceLabels = mapOf("LIGHT_NOVEL" to "Light novel"),
        countryLabels = mapOf("KR" to "South Korea"),
        relationLabels = mapOf("SEQUEL" to "Sequel"),
        infoAuthor = "Author",
        infoArt = "Art",
        infoDemographic = "Demographic",
        infoStudio = "Studio",
        monthNames = List(12) { "M${it + 1}" }
    )

    private fun map(detail: MediaDetail) = detail.toUiModel(strings, Color.Red)

    @Test
    fun animeMetadataIncludesSeasonAndStatus() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "Title",
                format = "TV", season = "SPRING", year = 2024, status = "RELEASING"
            )
        )
        assertEquals("TV · Spring 2024 · Airing", ui.heroMetadata)
    }

    @Test
    fun mangaMetadataIgnoresSeasonAndUsesPublishing() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.MANGA, title = "Title",
                format = "MANGA", season = "SPRING", year = 2020, status = "RELEASING"
            )
        )
        assertEquals("Manga · 2020 · Publishing", ui.heroMetadata)
    }

    @Test
    fun missingDataLeavesNoLooseSeparators() {
        val ui = map(MediaDetail(id = 1, type = MediaType.ANIME, title = "Title", status = "HIATUS"))
        assertEquals("Hiatus", ui.heroMetadata)
    }

    @Test
    fun nativeTitleHiddenWhenEqualToMainOrRomaji() {
        assertNull(map(MediaDetail(id = 1, type = MediaType.ANIME, title = "Naruto", titleNative = "Naruto")).titleNative)
        assertNull(
            map(MediaDetail(id = 1, type = MediaType.ANIME, title = "X", titleRomaji = "Naruto", titleNative = "Naruto")).titleNative
        )
        assertEquals(
            "ナルト",
            map(MediaDetail(id = 1, type = MediaType.ANIME, title = "Naruto", titleNative = "ナルト")).titleNative
        )
    }

    @Test
    fun statsIncludeBothRankingsAndFavorites() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "Title",
                averageScore = 85.0, rankingPosition = 12, popularityPosition = 40, favourites = 12_345,
                periodRanking = MediaPeriodRanking(rank = 3, type = "RATED", season = "SPRING", year = 2024)
            )
        )
        val stats = ui.stats!!
        assertEquals("8.5", stats.averageScore)
        assertEquals("#12", stats.ranking)
        assertEquals("#3 highest rated of Spring 2024", stats.periodRanking)
        assertEquals("#40", stats.popularity)
        assertEquals("12.3K favorites", stats.favourites)
    }

    @Test
    fun noStatsWhenNothingAvailable() {
        assertNull(map(MediaDetail(id = 1, type = MediaType.ANIME, title = "Title")).stats)
    }

    @Test
    fun animeInformationHasSeasonSourceDurationAndStudio() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "T", format = "TV", episodes = 12, durationMinutes = 24,
                season = "SPRING", year = 2024, source = "LIGHT_NOVEL", studio = "Studio A", author = "Ignored"
            )
        )
        assertEquals(
            listOf(
                "Format" to "TV",
                "Episodes" to "12",
                "Duration" to "24 min",
                "Season" to "Spring 2024",
                "Source" to "Light novel",
                "Studio" to "Studio A"
            ),
            ui.informationItems.map { it.label to it.value }
        )
    }

    @Test
    fun mangaInformationHasCountryAndUnknownSourceIsHumanized() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.MANGA, title = "T", chapters = 100, volumes = 10,
                source = "MULTIMEDIA_PROJECT", author = "A", artist = "A", countryOfOrigin = "KR", season = "SPRING"
            )
        )
        assertEquals(
            listOf(
                "Chapters" to "100",
                "Volumes" to "10",
                "Source" to "Multimedia project",
                "Author" to "A",
                "Country" to "South Korea"
            ),
            ui.informationItems.map { it.label to it.value }
        )
    }

    @Test
    fun tagsKeepSpoilerFlagAndRelevance() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "T",
                tags = listOf(MediaTag("Time Skip", 87, isSpoiler = true), MediaTag("Iyashikei", null))
            )
        )
        assertEquals(
            listOf(TagUiModel("Time Skip", "87%", true), TagUiModel("Iyashikei", null, false)),
            ui.tags
        )
    }

    @Test
    fun relationCardsSplitRelationTypeAndFormat() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "T",
                relations = listOf(
                    MediaRelation(id = 2, type = MediaType.ANIME, title = "T2", coverImageUrl = null, format = "TV", status = null, relationType = "SEQUEL"),
                    MediaRelation(id = 3, type = MediaType.MANGA, title = "T3", coverImageUrl = null, format = null, status = null, relationType = "UNKNOWN")
                )
            )
        )
        assertEquals(listOf("Sequel", null), ui.relations.map { it.badge })
        assertEquals(listOf(MediaCardBadgeTone.PRIMARY, null), ui.relations.map { it.badgeTone })
        assertEquals(listOf("TV", null), ui.relations.map { it.label })
        assertEquals(MediaType.MANGA, ui.relations[1].type)
    }

    @Test
    fun episodesKeepParsedNumberAndFallbackKey() {
        val ui = map(
            MediaDetail(
                id = 1, type = MediaType.ANIME, title = "T",
                episodeList = listOf(
                    Episode(number = 5, title = "Episode 5 - A", thumbnail = null, url = "u", site = "s"),
                    Episode(number = null, title = "Special", thumbnail = null, url = null, site = null)
                )
            )
        )
        assertEquals(listOf(5, 2), ui.episodesList.map { it.key })
        assertEquals(listOf(5, null), ui.episodesList.map { it.displayNumber })
    }
}
