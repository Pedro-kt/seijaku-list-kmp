package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.remote.LookupMedia
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ErrorReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MalImportAssemblerTest {

    private val mapper = MALXmlMapper()
    private val now = 1_800_000_000_000L

    private val frierenLookup = LookupMedia(
        id = 154587,
        idMal = 52991,
        mediaInfo = CachedMediaInfo(
            title = "Frieren: Beyond Journey's End",
            coverImage = "https://img.anili.st/frieren.jpg",
            totalEpisodes = 28,
            totalChapters = null,
            totalVolumes = null,
            mediaStatus = "FINISHED",
            format = "TV",
            startYear = 2023,
            genres = listOf("Adventure", "Drama", "Fantasy"),
            studios = listOf("Madhouse")
        )
    )

    private val bebopLookup = LookupMedia(
        id = 1,
        idMal = 1,
        mediaInfo = CachedMediaInfo(
            title = "Cowboy Bebop",
            coverImage = "https://img.anili.st/bebop.jpg",
            totalEpisodes = 26,
            totalChapters = null,
            totalVolumes = null,
            mediaStatus = "FINISHED",
            format = "TV",
            startYear = 1998
        )
    )

    private val berserkLookup = LookupMedia(
        id = 30002,
        idMal = 2,
        mediaInfo = CachedMediaInfo(
            title = "Berserk",
            coverImage = "https://img.anili.st/berserk.jpg",
            totalEpisodes = null,
            totalChapters = null,
            totalVolumes = null,
            mediaStatus = "RELEASING",
            format = "MANGA",
            startYear = 1989,
            genres = listOf("Action", "Drama"),
            studios = emptyList()
        )
    )

    @Test
    fun `idsToLookup asks MAL ids for a MAL export`() {
        val parsed = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        val request = MalImportAssembler.idsToLookup(parsed)

        assertEquals(listOf(52991, 1), request.malIds)
        assertTrue(request.aniListIds.isEmpty())
    }

    @Test
    fun `idsToLookup asks AniList ids for a legacy Seijaku export`() {
        val parsed = mapper.parse(MalXmlFixtures.legacySeijakuAnimeExport, MediaType.ANIME)

        val request = MalImportAssembler.idsToLookup(parsed)

        assertTrue(request.malIds.isEmpty())
        assertEquals(listOf(154587), request.aniListIds)
    }

    @Test
    fun `idsToLookup is empty for a Seijaku backup with media data`() {
        val xml = mapper.generate(
            listOf(MalXmlFixtures.entity(mediaId = 999001, idMal = null)),
            MediaType.ANIME
        ).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        assertTrue(MalImportAssembler.idsToLookup(parsed).isEmpty)
    }

    @Test
    fun `Berserk MAL id 2 is imported as AniList 30002`() {
        val parsed = mapper.parse(MalXmlFixtures.malMangaExport, MediaType.MANGA)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(2 to berserkLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(1, plan.toInsert.size)
        val entity = plan.toInsert.first()
        assertEquals(30002, entity.mediaId)
        assertEquals(2, entity.idMal)
        assertEquals(MediaType.MANGA.name, entity.mediaType)
        assertEquals("Berserk", entity.mediaTitle)
        assertEquals("https://img.anili.st/berserk.jpg", entity.mediaCoverImage)
        assertEquals("RELEASING", entity.mediaStatus)
        assertEquals("MANGA", entity.mediaFormat)
        assertEquals(1989, entity.mediaStartYear)
        assertEquals(370, entity.progress)
        assertEquals(41, entity.progressVolumes)
        assertEquals(1, entity.repeatCount)
        assertEquals("dark fantasy", entity.notes)
        assertEquals(now, entity.idMalCheckedAt)
        assertTrue(plan.errors.isEmpty())
        assertTrue(plan.conflicts.isEmpty())
    }

    @Test
    fun `Frieren MAL id 52991 is imported as AniList 154587 with user data`() {
        val parsed = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup, 1 to bebopLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(2, plan.toInsert.size)
        val frieren = plan.toInsert.first { it.mediaId == 154587 }
        assertEquals(52991, frieren.idMal)
        assertEquals(10, frieren.progress)
        assertEquals(9f, frieren.score)
        assertEquals(MediaListStatus.CURRENT.name, frieren.status)
        assertEquals("Best fantasy of the decade", frieren.notes)
        assertEquals(28, frieren.mediaTotalEpisodes)
        assertEquals("[\"Adventure\",\"Drama\",\"Fantasy\"]", frieren.mediaGenres)
        assertEquals("[\"Madhouse\"]", frieren.mediaStudios)
        assertEquals(2, plan.successful.size)
        assertEquals(2, plan.toImportResult().successCount)
        assertEquals(2, plan.totalProcessed)
    }

    @Test
    fun `imported entries are pending upload`() {
        val parsed = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup, 1 to bebopLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertTrue(plan.toInsert.all { it.needsSync && !it.isSynced && it.anilistEntryId == null })
        assertTrue(plan.toInsert.all { it.updatedAt == now })
    }

    @Test
    fun `entry not found on AniList is reported with its title and the rest is imported`() {
        val parsed = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(1 to bebopLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(1, plan.toInsert.size)
        assertEquals(1, plan.toInsert.first().mediaId)
        assertEquals(1, plan.errors.size)
        val error = plan.errors.first()
        assertEquals(ErrorReason.NOT_FOUND_ON_ANILIST, error.reason)
        assertEquals("Sousou no Frieren", error.title)
        assertEquals(52991, error.mediaId)
        assertEquals(0, error.xmlEntryIndex)
    }

    @Test
    fun `existing entry is offered as conflict by resolved AniList id`() {
        val parsed = mapper.parse(MalXmlFixtures.malAnimeExport, MediaType.ANIME)
        val existing = MalXmlFixtures.entity(mediaId = 154587, idMal = 52991, progress = 3, totalEpisodes = 28)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup, 1 to bebopLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = mapOf(154587 to existing),
            now = now
        )

        assertEquals(1, plan.conflicts.size)
        val conflict = plan.conflicts.first()
        assertEquals(154587, conflict.mediaId)
        assertEquals(3, conflict.localEntry.progress)
        assertEquals(10, conflict.importedEntry.progress)
        assertEquals(1, plan.toInsert.size)
        assertFalse(plan.toInsert.any { it.mediaId == 154587 })
    }

    @Test
    fun `duplicated MAL id keeps the most recently updated entry`() {
        val parsed = MalParseResult(
            mediaType = MediaType.ANIME,
            source = MalFileSource.MAL,
            entries = listOf(
                parsedEntry(index = 0, malId = 52991, progress = 2, lastUpdatedMs = 1_000L),
                parsedEntry(index = 1, malId = 52991, progress = 7, lastUpdatedMs = 5_000L)
            )
        )

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(1, plan.toInsert.size)
        assertEquals(7, plan.toInsert.first().progress)
        assertEquals(2, plan.totalProcessed)
    }

    @Test
    fun `duplicates with the same timestamp keep the first entry`() {
        val parsed = MalParseResult(
            mediaType = MediaType.ANIME,
            source = MalFileSource.MAL,
            entries = listOf(
                parsedEntry(index = 0, malId = 52991, progress = 2, lastUpdatedMs = null),
                parsedEntry(index = 1, malId = 52991, progress = 7, lastUpdatedMs = null)
            )
        )

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(1, plan.toInsert.size)
        assertEquals(2, plan.toInsert.first().progress)
    }

    @Test
    fun `different MAL ids resolving to the same AniList id are imported once`() {
        val parsed = MalParseResult(
            mediaType = MediaType.ANIME,
            source = MalFileSource.MAL,
            entries = listOf(
                parsedEntry(index = 0, malId = 52991, progress = 2, lastUpdatedMs = 9_000L),
                parsedEntry(index = 1, malId = 60000, progress = 7, lastUpdatedMs = 1_000L)
            )
        )

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup, 60000 to frierenLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertEquals(1, plan.toInsert.size)
        assertEquals(154587, plan.toInsert.first().mediaId)
        assertEquals(2, plan.toInsert.first().progress)
    }

    @Test
    fun `inconsistent progress is reported as validation error`() {
        val parsed = MalParseResult(
            mediaType = MediaType.ANIME,
            source = MalFileSource.MAL,
            entries = listOf(
                parsedEntry(index = 0, malId = 52991, progress = 5, status = MediaListStatus.PLANNING)
            )
        )

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = mapOf(52991 to frierenLookup),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(ErrorReason.VALIDATION_FAILED, plan.errors.single().reason)
    }

    @Test
    fun `offline Seijaku backup uses media data from the file`() {
        val xml = mapper.generate(
            listOf(
                MalXmlFixtures.entity(
                    mediaId = 999001,
                    idMal = null,
                    title = "AniList only",
                    progress = 4,
                    totalEpisodes = 12,
                    notes = "Backup note"
                )
            ),
            MediaType.ANIME
        ).xml
        val parsed = mapper.parse(xml, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = emptyMap(),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertTrue(plan.errors.isEmpty())
        val entity = plan.toInsert.single()
        assertEquals(999001, entity.mediaId)
        assertNull(entity.idMal)
        assertNull(entity.idMalCheckedAt)
        assertEquals("AniList only", entity.mediaTitle)
        assertEquals("https://img.anili.st/999001.jpg", entity.mediaCoverImage)
        assertEquals(12, entity.mediaTotalEpisodes)
        assertEquals("FINISHED", entity.mediaStatus)
        assertEquals("TV", entity.mediaFormat)
        assertEquals(2023, entity.mediaStartYear)
        assertEquals("[\"Adventure\",\"Drama\"]", entity.mediaGenres)
        assertEquals("[\"Madhouse\"]", entity.mediaStudios)
        assertEquals("Backup note", entity.notes)
        assertTrue(entity.needsSync)
    }

    @Test
    fun `legacy Seijaku export resolves by AniList id`() {
        val parsed = mapper.parse(MalXmlFixtures.legacySeijakuAnimeExport, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = emptyMap(),
            lookupsByAniListId = mapOf(154587 to frierenLookup),
            existingByAniListId = emptyMap(),
            now = now
        )

        val entity = plan.toInsert.single()
        assertEquals(154587, entity.mediaId)
        assertEquals(52991, entity.idMal)
        assertEquals("Old note", entity.notes)
    }

    @Test
    fun `legacy Seijaku export without lookup is not found`() {
        val parsed = mapper.parse(MalXmlFixtures.legacySeijakuAnimeExport, MediaType.ANIME)

        val plan = MalImportAssembler.assemble(
            parsed = parsed,
            lookupsByMalId = emptyMap(),
            lookupsByAniListId = emptyMap(),
            existingByAniListId = emptyMap(),
            now = now
        )

        assertTrue(plan.toInsert.isEmpty())
        assertEquals(ErrorReason.NOT_FOUND_ON_ANILIST, plan.errors.single().reason)
    }

    private fun parsedEntry(
        index: Int,
        malId: Int?,
        aniListId: Int? = null,
        progress: Int = 0,
        status: MediaListStatus = MediaListStatus.CURRENT,
        lastUpdatedMs: Long? = null
    ): ParsedMalEntry {
        val info = CachedMediaInfo(
            title = "Entry $index",
            coverImage = null,
            totalEpisodes = null,
            totalChapters = null,
            totalVolumes = null
        )
        return ParsedMalEntry(
            index = index,
            malId = malId,
            aniListId = aniListId,
            title = "Entry $index",
            status = status,
            progress = progress,
            progressVolumes = null,
            score = null,
            startDate = null,
            finishDate = null,
            repeatCount = 0,
            notes = null,
            fileInfo = info,
            fileMedia = null,
            lastUpdatedMs = lastUpdatedMs
        )
    }
}
