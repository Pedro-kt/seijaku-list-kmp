package com.yumedev.seijakulistkmp.features.tracking.data

import com.yumedev.seijakulistkmp.features.achievements.listEntry
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaMetadataBackfill
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MediaMetadataBackfillTest {

    private fun remote(
        format: String? = "TV",
        genres: List<String>? = listOf("Action"),
        studios: List<String>? = listOf("Madhouse"),
        episodes: Int? = 12
    ) = CachedMediaInfo(
        title = "Title",
        coverImage = null,
        totalEpisodes = episodes,
        totalChapters = null,
        totalVolumes = null,
        format = format,
        genres = genres,
        studios = studios
    )

    @Test
    fun `entry without genres needs metadata`() {
        assertTrue(MediaMetadataBackfill.needsMetadata(listEntry(1, studios = "[]", format = "TV")))
    }

    @Test
    fun `anime without studios needs metadata but manga does not`() {
        assertTrue(MediaMetadataBackfill.needsMetadata(listEntry(1, genres = "[]", format = "TV")))
        assertFalse(MediaMetadataBackfill.needsMetadata(listEntry(1, mediaType = "MANGA", genres = "[]", format = "MANGA")))
    }

    @Test
    fun `translated format needs metadata`() {
        assertTrue(MediaMetadataBackfill.needsMetadata(listEntry(1, genres = "[]", studios = "[]", format = "Serie TV")))
    }

    @Test
    fun `complete entry needs nothing`() {
        assertFalse(MediaMetadataBackfill.needsMetadata(listEntry(1, genres = "[]", studios = "[]", format = "OVA")))
        assertFalse(MediaMetadataBackfill.needsMetadata(listEntry(1, genres = "[]", studios = "[]", format = null)))
    }

    @Test
    fun `remote data fills genres, studios, raw format and episodes`() {
        val result = MediaMetadataBackfill.resolve(listEntry(1, format = "Serie TV"), remote())
        assertEquals("[\"Action\"]", result.genres)
        assertEquals("[\"Madhouse\"]", result.studios)
        assertEquals("TV", result.format)
        assertEquals(12, result.totalEpisodes)
    }

    @Test
    fun `remote data replaces old studio lists`() {
        val entry = listEntry(1, genres = "[]", studios = "[\"Madhouse\",\"Aniplex\"]", format = "TV")
        val result = MediaMetadataBackfill.resolve(entry, remote())
        assertEquals("[\"Madhouse\"]", result.studios)
    }

    @Test
    fun `manga keeps its studios and episodes untouched`() {
        val entry = listEntry(1, mediaType = "MANGA", format = "MANGA")
        val result = MediaMetadataBackfill.resolve(entry, remote(format = "MANGA", studios = listOf("X"), episodes = 5))
        assertEquals(null, result.studios)
        assertEquals(null, result.totalEpisodes)
        assertEquals("MANGA", result.format)
    }

    @Test
    fun `missing remote media is marked as checked without inventing data`() {
        val result = MediaMetadataBackfill.resolve(listEntry(1, format = "Serie TV"), null)
        assertEquals("[]", result.genres)
        assertEquals("[]", result.studios)
        assertEquals(null, result.format)
        assertFalse(
            MediaMetadataBackfill.needsMetadata(
                listEntry(1, genres = result.genres, studios = result.studios, format = result.format)
            )
        )
    }

    @Test
    fun `remote without format keeps a raw local format`() {
        val result = MediaMetadataBackfill.resolve(listEntry(1, format = "ONA"), remote(format = null))
        assertEquals("ONA", result.format)
    }
}
