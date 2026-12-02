package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MALXmlParseTest {

    private val mapper = MALXmlMapper()

    @Test
    fun `parse tolerates a real MAL anime export`() {
        val result = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        assertEquals(MalFileSource.MAL, result.source)
        assertEquals(2, result.entries.size)

        val frieren = result.entries[0]
        assertEquals(0, frieren.index)
        assertEquals(52991, frieren.malId)
        assertNull(frieren.aniListId)
        assertEquals("Sousou no Frieren", frieren.title)
        assertEquals(MediaListStatus.CURRENT, frieren.status)
        assertEquals(10, frieren.progress)
        assertEquals(9f, frieren.score)
        assertEquals("2024-01-05", frieren.startDate)
        assertNull(frieren.finishDate)
        assertEquals(0, frieren.repeatCount)
        assertEquals(28, frieren.fileInfo.totalEpisodes)
        assertNull(frieren.fileMedia)
        assertNull(frieren.lastUpdatedMs)

        val bebop = result.entries[1]
        assertEquals(1, bebop.malId)
        assertEquals(MediaListStatus.COMPLETED, bebop.status)
        assertEquals(2, bebop.repeatCount)
        assertEquals("2020-03-20", bebop.finishDate)
        assertNull(bebop.notes)
    }

    @Test
    fun `parse tolerates a real MAL manga export`() {
        val result = mapper.parse(MalXmlFixtures.malMangaExport, MediaType.MANGA)

        assertEquals(MalFileSource.MAL, result.source)
        assertEquals(1, result.entries.size)

        val berserk = result.entries.first()
        assertEquals(2, berserk.malId)
        assertNull(berserk.aniListId)
        assertEquals("Berserk", berserk.title)
        assertEquals(MediaListStatus.CURRENT, berserk.status)
        assertEquals(370, berserk.progress)
        assertEquals(41, berserk.progressVolumes)
        assertEquals(10f, berserk.score)
        assertEquals(1, berserk.repeatCount)
        assertNull(berserk.fileInfo.totalChapters)
        assertNull(berserk.fileInfo.totalVolumes)
        assertNull(berserk.fileMedia)
    }

    @Test
    fun `parse reads notes from my_comments first`() {
        val result = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        assertEquals("Best fantasy of the decade", result.entries[0].notes)
    }

    @Test
    fun `parse falls back to my_tags when my_comments is blank`() {
        val result = mapper.parse(MalXmlFixtures.malMangaExport, MediaType.MANGA)

        assertEquals("dark fantasy", result.entries.first().notes)
    }

    @Test
    fun `parse rejects a manga file imported as anime`() {
        assertFailsWith<MALXmlParseException> {
            mapper.parse(MalXmlFixtures.malMangaExport, MediaType.ANIME)
        }
    }

    @Test
    fun `parse rejects content that is not XML`() {
        assertFailsWith<MALXmlParseException> {
            mapper.parse("not an xml file", MediaType.ANIME)
        }
    }

    @Test
    fun `parse rejects blank content`() {
        assertFailsWith<MALXmlParseException> {
            mapper.parse("   ", MediaType.ANIME)
        }
    }

    @Test
    fun `parse accepts rereading flag as text`() {
        val xml = MalXmlFixtures.malMangaExport.replace(
            "<my_rereading>NO</my_rereading>",
            "<my_rereading>YES</my_rereading>"
        )

        val result = mapper.parse(xml, MediaType.MANGA)

        assertEquals(MediaListStatus.REPEATING, result.entries.first().status)
    }

    @Test
    fun `parse detects legacy Seijaku anime export and treats its id as AniList`() {
        val result = mapper.parse(MalXmlFixtures.legacySeijakuAnimeExport, MediaType.ANIME)

        assertEquals(MalFileSource.SEIJAKU_LEGACY, result.source)
        val entry = result.entries.first()
        assertEquals(154587, entry.aniListId)
        assertNull(entry.malId)
        assertNull(entry.fileMedia)
        assertEquals("Old note", entry.notes)
        assertEquals(1704412800000L, entry.lastUpdatedMs)
        assertEquals("https://img.anili.st/frieren.jpg", entry.fileInfo.coverImage)
    }

    @Test
    fun `parse detects legacy Seijaku manga export and treats its id as AniList`() {
        val result = mapper.parse(MalXmlFixtures.legacySeijakuMangaExport, MediaType.MANGA)

        assertEquals(MalFileSource.SEIJAKU_LEGACY, result.source)
        val entry = result.entries.first()
        assertEquals(30002, entry.aniListId)
        assertNull(entry.malId)
    }

    @Test
    fun `parse does not treat a MAL export as legacy Seijaku`() {
        val result = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        assertEquals(MalFileSource.MAL, result.source)
        assertTrue(result.entries.all { it.aniListId == null })
    }

    @Test
    fun `parse treats a legacy looking file with user_name as MAL`() {
        val xml = MalXmlFixtures.legacySeijakuAnimeExport.replace(
            "<user_export_type>1</user_export_type>",
            "<user_name>someone</user_name><user_export_type>1</user_export_type>"
        )

        val result = mapper.parse(xml, MediaType.ANIME)

        assertEquals(MalFileSource.MAL, result.source)
        assertEquals(154587, result.entries.first().malId)
    }

    @Test
    fun `generate writes MAL id and notes in comments`() {
        val entries = listOf(
            MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, notes = "Great", totalEpisodes = 28, progress = 3)
        )

        val export = mapper.generate(entries, MediaType.ANIME)

        assertTrue(export.xml.contains("<series_animedb_id>52991</series_animedb_id>"))
        assertTrue(export.xml.contains("<my_comments><![CDATA[Great]]></my_comments>"))
        assertTrue(export.xml.contains("<my_tags><![CDATA[]]></my_tags>"))
        assertTrue(export.xml.contains("<seijaku_anilist_id>154587</seijaku_anilist_id>"))
        assertTrue(export.xml.contains("<seijaku_export_version>1</seijaku_export_version>"))
        assertTrue(export.xml.contains("<user_export_type>1</user_export_type>"))
        assertEquals(0, export.unmatchedMalCount)
    }

    @Test
    fun `generate counts entries without MAL id and writes zero`() {
        val entries = listOf(
            MalXmlFixtures.entity(mediaId = 154587, idMal = 52991),
            MalXmlFixtures.entity(mediaId = 999001, idMal = null)
        )

        val export = mapper.generate(entries, MediaType.ANIME)

        assertTrue(export.xml.contains("<series_animedb_id>0</series_animedb_id>"))
        assertEquals(1, export.unmatchedMalCount)
    }

    @Test
    fun `generate writes manga with MAL manga tags`() {
        val entries = listOf(
            MalXmlFixtures.entity(
                mediaId = 30002,
                mediaType = MediaType.MANGA,
                idMal = 2,
                title = "Berserk",
                progress = 370,
                progressVolumes = 41,
                repeatCount = 1,
                mediaStatus = "RELEASING",
                format = "MANGA"
            )
        )

        val export = mapper.generate(entries, MediaType.MANGA)

        assertTrue(export.xml.contains("<user_export_type>2</user_export_type>"))
        assertTrue(export.xml.contains("<manga_mangadb_id>2</manga_mangadb_id>"))
        assertTrue(export.xml.contains("<my_read_chapters>370</my_read_chapters>"))
        assertTrue(export.xml.contains("<my_times_read>1</my_times_read>"))
    }

    @Test
    fun `round trip keeps a note containing CDATA terminator and special characters`() {
        val note = "Ending ]]> twist & <spoilers> \"quoted\""
        val title = "Title with ]]> and & < >"
        val entries = listOf(
            MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, title = title, notes = note)
        )

        val xml = mapper.generate(entries, MediaType.ANIME).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        val entry = parsed.entries.first()
        assertEquals(note, entry.notes)
        assertEquals(title, entry.title)
    }

    @Test
    fun `round trip keeps half point score`() {
        val entries = listOf(
            MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, score = 7.5f)
        )

        val xml = mapper.generate(entries, MediaType.ANIME).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        assertTrue(xml.contains("<my_score>7</my_score>"))
        assertTrue(xml.contains("<seijaku_score>7.5</seijaku_score>"))
        assertEquals(7.5f, parsed.entries.first().score)
    }

    @Test
    fun `parse falls back to my_score when seijaku_score is invalid`() {
        val xml = mapper.generate(
            listOf(MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, score = 8f)),
            MediaType.ANIME
        ).xml.replace(Regex("<seijaku_score>[^<]*</seijaku_score>"), "<seijaku_score>abc</seijaku_score>")

        val parsed = mapper.parse(xml, MediaType.ANIME)

        assertEquals(8f, parsed.entries.first().score)
    }

    @Test
    fun `generate removes control characters invalid in XML`() {
        val entries = listOf(
            MalXmlFixtures.entity(mediaId = 1, idMal = 1, notes = "a\u0001b\u0008c\td")
        )

        val xml = mapper.generate(entries, MediaType.ANIME).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        assertFalse(xml.contains('\u0001'))
        assertEquals("abc\td", parsed.entries.first().notes)
    }

    @Test
    fun `round trip of Seijaku backup keeps entries without MAL id`() {
        val entries = listOf(
            MalXmlFixtures.entity(
                mediaId = 999001,
                idMal = null,
                title = "AniList only",
                status = MediaListStatus.CURRENT,
                progress = 4,
                totalEpisodes = 12,
                score = 8f,
                repeatCount = 1,
                notes = "Backup note"
            ),
            MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, title = "Frieren", totalEpisodes = 28)
        )

        val xml = mapper.generate(entries, MediaType.ANIME).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        assertEquals(MalFileSource.SEIJAKU, parsed.source)
        val backup = parsed.entries[0]
        assertEquals(999001, backup.aniListId)
        assertNull(backup.malId)
        assertEquals(4, backup.progress)
        assertEquals(8f, backup.score)
        assertEquals(1, backup.repeatCount)
        assertEquals("Backup note", backup.notes)
        assertEquals(1_704_412_800_000L, backup.lastUpdatedMs)

        val media = assertNotNull(backup.fileMedia)
        assertEquals("AniList only", media.title)
        assertEquals("https://img.anili.st/999001.jpg", media.coverImage)
        assertEquals(12, media.totalEpisodes)
        assertEquals("FINISHED", media.mediaStatus)
        assertEquals("TV", media.format)
        assertEquals(2023, media.startYear)
        assertEquals(listOf("Adventure", "Drama"), media.genres)
        assertEquals(listOf("Madhouse"), media.studios)

        val frieren = parsed.entries[1]
        assertEquals(154587, frieren.aniListId)
        assertEquals(52991, frieren.malId)
        assertNotNull(frieren.fileMedia)
    }

    @Test
    fun `round trip of Seijaku manga backup keeps volumes and totals`() {
        val entries = listOf(
            MalXmlFixtures.entity(
                mediaId = 30002,
                mediaType = MediaType.MANGA,
                idMal = 2,
                title = "Berserk",
                progress = 370,
                progressVolumes = 41,
                totalChapters = 380,
                totalVolumes = 42,
                mediaStatus = "RELEASING",
                format = "MANGA",
                studios = null
            )
        )

        val xml = mapper.generate(entries, MediaType.MANGA).xml
        val parsed = mapper.parse(xml, MediaType.MANGA)

        assertEquals(MalFileSource.SEIJAKU, parsed.source)
        val entry = parsed.entries.first()
        assertEquals(30002, entry.aniListId)
        assertEquals(2, entry.malId)
        assertEquals(41, entry.progressVolumes)
        val media = assertNotNull(entry.fileMedia)
        assertEquals(380, media.totalChapters)
        assertEquals(42, media.totalVolumes)
        assertNull(media.studios)
    }
}
