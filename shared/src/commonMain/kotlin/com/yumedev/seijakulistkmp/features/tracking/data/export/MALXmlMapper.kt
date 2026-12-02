package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ExportResult
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import nl.adaptivity.xmlutil.serialization.XML

class MALXmlMapper {
    private val xml = XML {
        autoPolymorphic = true
        indentString = "  "
        defaultPolicy {
            ignoreUnknownChildren()
        }
    }

    fun parse(xmlContent: String, mediaType: MediaType): MalParseResult {
        if (xmlContent.isBlank()) {
            throw MALXmlParseException("XML content cannot be blank")
        }

        val root = try {
            xml.decodeFromString(MALXmlRoot.serializer(), xmlContent.trimStart('﻿', ' ', '\t', '\r', '\n'))
        } catch (e: Exception) {
            throw MALXmlParseException("Failed to parse MAL XML: ${e.message}", e)
        }

        validateXmlStructure(root, mediaType)

        val source = detectSource(root, mediaType)
        val entries = when (mediaType) {
            MediaType.ANIME -> root.anime.mapIndexed { index, entry -> entry.toParsed(index, source) }
            MediaType.MANGA -> root.manga.mapIndexed { index, entry -> entry.toParsed(index, source) }
        }
        return MalParseResult(mediaType = mediaType, source = source, entries = entries)
    }

    fun parseMALXml(xmlContent: String, mediaType: MediaType): List<MediaListEntryEntity> {
        require(xmlContent.isNotBlank()) { "XML content cannot be blank" }
        return parse(xmlContent, mediaType).entries.map { it.toLegacyEntity(mediaType) }
    }

    private fun validateXmlStructure(root: MALXmlRoot, expectedMediaType: MediaType) {
        val expectedExportType = if (expectedMediaType == MediaType.ANIME) 1 else 2
        val declaredExportType = root.myinfo.userExportType?.trim()?.toIntOrNull()

        if (declaredExportType != null && declaredExportType != expectedExportType) {
            throw MALXmlParseException(
                "Invalid export type. Expected $expectedExportType for ${expectedMediaType.name}, " +
                        "but got $declaredExportType"
            )
        }

        val entriesCount = when (expectedMediaType) {
            MediaType.ANIME -> root.anime.size
            MediaType.MANGA -> root.manga.size
        }

        if (entriesCount == 0) {
            throw MALXmlParseException("No ${expectedMediaType.name.lowercase()} entries found in XML")
        }
    }

    private fun detectSource(root: MALXmlRoot, mediaType: MediaType): MalFileSource {
        val info = root.myinfo
        if (!info.seijakuExportVersion.isNullOrBlank()) return MalFileSource.SEIJAKU
        if (!info.userId.isNullOrBlank() || !info.userName.isNullOrBlank()) return MalFileSource.MAL

        val looksLegacy = when (mediaType) {
            MediaType.ANIME -> root.anime.isNotEmpty() && root.anime.all {
                isLegacyMarkers(it.seriesType, it.seriesStatus, it.myId, it.myLastUpdated)
            }
            MediaType.MANGA -> root.manga.isNotEmpty() && root.manga.all {
                it.mangaMangadbId == null && it.seriesMangadbId != null &&
                        isLegacyMarkers(it.seriesType, it.seriesStatus, it.myId, it.myLastUpdated)
            }
        }
        return if (looksLegacy) MalFileSource.SEIJAKU_LEGACY else MalFileSource.MAL
    }

    private fun isLegacyMarkers(
        seriesType: String?,
        seriesStatus: String?,
        myId: String?,
        myLastUpdated: String?
    ): Boolean {
        return seriesType?.trim() == "0" &&
                seriesStatus?.trim() == "1" &&
                myId?.trim() == "0" &&
                myLastUpdated != null
    }

    fun generate(entries: List<MediaListEntryEntity>, mediaType: MediaType): ExportResult {
        val isAnime = mediaType == MediaType.ANIME
        val xmlContent = buildString {
            appendLine("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>")
            appendLine("<myanimelist>")
            appendLine("  <myinfo>")
            appendLine("    <user_export_type>${if (isAnime) 1 else 2}</user_export_type>")

            val stats = calculateStats(entries)
            if (isAnime) {
                appendLine("    <user_total_anime>${entries.size}</user_total_anime>")
                appendLine("    <user_total_watching>${stats[MediaListStatus.CURRENT] ?: 0}</user_total_watching>")
                appendLine("    <user_total_completed>${stats[MediaListStatus.COMPLETED] ?: 0}</user_total_completed>")
                appendLine("    <user_total_onhold>${stats[MediaListStatus.PAUSED] ?: 0}</user_total_onhold>")
                appendLine("    <user_total_dropped>${stats[MediaListStatus.DROPPED] ?: 0}</user_total_dropped>")
                appendLine("    <user_total_plantowatch>${stats[MediaListStatus.PLANNING] ?: 0}</user_total_plantowatch>")
            } else {
                appendLine("    <user_total_manga>${entries.size}</user_total_manga>")
                appendLine("    <user_total_reading>${stats[MediaListStatus.CURRENT] ?: 0}</user_total_reading>")
                appendLine("    <user_total_completed>${stats[MediaListStatus.COMPLETED] ?: 0}</user_total_completed>")
                appendLine("    <user_total_onhold>${stats[MediaListStatus.PAUSED] ?: 0}</user_total_onhold>")
                appendLine("    <user_total_dropped>${stats[MediaListStatus.DROPPED] ?: 0}</user_total_dropped>")
                appendLine("    <user_total_plantoread>${stats[MediaListStatus.PLANNING] ?: 0}</user_total_plantoread>")
            }
            appendLine("    <seijaku_export_version>$SEIJAKU_EXPORT_VERSION</seijaku_export_version>")
            appendLine("  </myinfo>")

            entries.forEach { entry ->
                appendLine()
                if (isAnime) appendAnimeEntry(entry) else appendMangaEntry(entry)
            }

            appendLine("</myanimelist>")
        }
        return ExportResult(
            xml = xmlContent,
            unmatchedMalCount = entries.count { (it.idMal ?: 0) <= 0 }
        )
    }

    fun generateMALXml(entries: List<MediaListEntryEntity>, mediaType: MediaType): String {
        return generate(entries, mediaType).xml
    }

    private fun StringBuilder.appendAnimeEntry(entry: MediaListEntryEntity) {
        val status = parseStatus(entry.status)
        val isRepeating = status == MediaListStatus.REPEATING
        appendLine("  <anime>")
        appendLine("    <series_animedb_id>${malIdOf(entry)}</series_animedb_id>")
        appendLine("    <series_title>${cdata(entry.mediaTitle)}</series_title>")
        appendLine("    <series_type>${text(malAnimeType(entry.mediaFormat))}</series_type>")
        appendLine("    <series_episodes>${entry.mediaTotalEpisodes ?: 0}</series_episodes>")
        appendLine("    <series_image>${cdata(entry.mediaCoverImage)}</series_image>")
        appendLine("    <my_id>0</my_id>")
        appendLine("    <my_watched_episodes>${entry.progress}</my_watched_episodes>")
        appendLine("    <my_start_date>${text(entry.startDate ?: EMPTY_DATE)}</my_start_date>")
        appendLine("    <my_finish_date>${text(entry.finishDate ?: EMPTY_DATE)}</my_finish_date>")
        appendLine("    <my_score>${entry.score?.toInt() ?: 0}</my_score>")
        appendLine("    <my_status>${text(status.toMALStatus(MediaType.ANIME))}</my_status>")
        appendLine("    <my_comments>${cdata(entry.notes)}</my_comments>")
        appendLine("    <my_times_watched>${entry.repeatCount}</my_times_watched>")
        appendLine("    <my_tags>${cdata(null)}</my_tags>")
        appendLine("    <my_rewatching>${if (isRepeating) 1 else 0}</my_rewatching>")
        appendLine("    <my_rewatching_ep>${if (isRepeating) entry.progress else 0}</my_rewatching_ep>")
        appendLine("    <my_last_updated>${entry.updatedAt / 1000}</my_last_updated>")
        appendSeijakuTags(entry)
        appendLine("  </anime>")
    }

    private fun StringBuilder.appendMangaEntry(entry: MediaListEntryEntity) {
        val status = parseStatus(entry.status)
        val isRepeating = status == MediaListStatus.REPEATING
        appendLine("  <manga>")
        appendLine("    <manga_mangadb_id>${malIdOf(entry)}</manga_mangadb_id>")
        appendLine("    <manga_title>${cdata(entry.mediaTitle)}</manga_title>")
        appendLine("    <manga_volumes>${entry.mediaTotalVolumes ?: 0}</manga_volumes>")
        appendLine("    <manga_chapters>${entry.mediaTotalChapters ?: 0}</manga_chapters>")
        appendLine("    <series_image>${cdata(entry.mediaCoverImage)}</series_image>")
        appendLine("    <my_id>0</my_id>")
        appendLine("    <my_read_volumes>${entry.progressVolumes ?: 0}</my_read_volumes>")
        appendLine("    <my_read_chapters>${entry.progress}</my_read_chapters>")
        appendLine("    <my_start_date>${text(entry.startDate ?: EMPTY_DATE)}</my_start_date>")
        appendLine("    <my_finish_date>${text(entry.finishDate ?: EMPTY_DATE)}</my_finish_date>")
        appendLine("    <my_score>${entry.score?.toInt() ?: 0}</my_score>")
        appendLine("    <my_status>${text(status.toMALStatus(MediaType.MANGA))}</my_status>")
        appendLine("    <my_comments>${cdata(entry.notes)}</my_comments>")
        appendLine("    <my_times_read>${entry.repeatCount}</my_times_read>")
        appendLine("    <my_tags>${cdata(null)}</my_tags>")
        appendLine("    <my_rereading>${if (isRepeating) 1 else 0}</my_rereading>")
        appendLine("    <my_rereading_chap>${if (isRepeating) entry.progress else 0}</my_rereading_chap>")
        appendLine("    <my_last_updated>${entry.updatedAt / 1000}</my_last_updated>")
        appendSeijakuTags(entry)
        appendLine("  </manga>")
    }

    private fun StringBuilder.appendSeijakuTags(entry: MediaListEntryEntity) {
        appendLine("    <seijaku_anilist_id>${entry.mediaId}</seijaku_anilist_id>")
        entry.score?.takeIf { it > 0f }?.let { appendLine("    <seijaku_score>${it}</seijaku_score>") }
        appendLine("    <seijaku_media_status>${text(entry.mediaStatus)}</seijaku_media_status>")
        appendLine("    <seijaku_media_format>${text(entry.mediaFormat)}</seijaku_media_format>")
        appendLine("    <seijaku_media_year>${entry.mediaStartYear ?: ""}</seijaku_media_year>")
        appendLine("    <seijaku_genres>${cdata(entry.mediaGenres)}</seijaku_genres>")
        appendLine("    <seijaku_studios>${cdata(entry.mediaStudios)}</seijaku_studios>")
    }

    private fun malIdOf(entry: MediaListEntryEntity): Int = entry.idMal?.takeIf { it > 0 } ?: 0

    private fun parseStatus(status: String): MediaListStatus {
        return MediaListStatus.entries.firstOrNull { it.name == status } ?: MediaListStatus.PLANNING
    }

    private fun malAnimeType(format: String?): String {
        return when (format?.uppercase()) {
            "TV", "TV_SHORT" -> "TV"
            "MOVIE" -> "Movie"
            "SPECIAL" -> "Special"
            "OVA" -> "OVA"
            "ONA" -> "ONA"
            "MUSIC" -> "Music"
            else -> "Unknown"
        }
    }

    private fun calculateStats(entries: List<MediaListEntryEntity>): Map<MediaListStatus, Int> {
        return entries.groupBy { parseStatus(it.status) }
            .mapValues { it.value.size }
    }

    companion object {
        const val SEIJAKU_EXPORT_VERSION = 1
        private const val EMPTY_DATE = "0000-00-00"

        internal fun cdata(value: String?): String {
            val clean = stripInvalidXmlChars(value.orEmpty())
            return "<![CDATA[" + clean.replace("]]>", "]]]]><![CDATA[>") + "]]>"
        }

        internal fun text(value: String?): String {
            return stripInvalidXmlChars(value.orEmpty())
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
        }

        internal fun stripInvalidXmlChars(value: String): String {
            if (value.none { isInvalidXmlChar(it) }) return value
            return value.filterNot { isInvalidXmlChar(it) }
        }

        private fun isInvalidXmlChar(c: Char): Boolean {
            val code = c.code
            return (code < 0x20 && c != '\t' && c != '\n' && c != '\r') || code == 0xFFFE || code == 0xFFFF
        }
    }
}

class MALXmlParseException(message: String, cause: Throwable? = null) : Exception(message, cause)
