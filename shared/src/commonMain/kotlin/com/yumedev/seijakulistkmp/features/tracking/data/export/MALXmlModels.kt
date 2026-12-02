package com.yumedev.seijakulistkmp.features.tracking.data.export

import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.serialization.XmlElement
import nl.adaptivity.xmlutil.serialization.XmlSerialName

@Serializable
@XmlSerialName("myanimelist", "", "")
data class MALXmlRoot(
    @XmlElement(true)
    val myinfo: MyInfo = MyInfo(),

    @XmlSerialName("anime", "", "")
    @XmlElement(true)
    val anime: List<AnimeEntry> = emptyList(),

    @XmlSerialName("manga", "", "")
    @XmlElement(true)
    val manga: List<MangaEntry> = emptyList()
)

@Serializable
@XmlSerialName("myinfo", "", "")
data class MyInfo(
    @XmlSerialName("user_id", "", "")
    @XmlElement(true)
    val userId: String? = null,

    @XmlSerialName("user_name", "", "")
    @XmlElement(true)
    val userName: String? = null,

    @XmlSerialName("user_export_type", "", "")
    @XmlElement(true)
    val userExportType: String? = null,

    @XmlSerialName("seijaku_export_version", "", "")
    @XmlElement(true)
    val seijakuExportVersion: String? = null
)

@Serializable
@XmlSerialName("anime", "", "")
data class AnimeEntry(
    @XmlSerialName("series_animedb_id", "", "")
    @XmlElement(true)
    val seriesAnimedbId: String = "",

    @XmlSerialName("series_title", "", "")
    @XmlElement(true)
    val seriesTitle: String = "",

    @XmlSerialName("series_type", "", "")
    @XmlElement(true)
    val seriesType: String? = null,

    @XmlSerialName("series_episodes", "", "")
    @XmlElement(true)
    val seriesEpisodes: String = "",

    @XmlSerialName("series_status", "", "")
    @XmlElement(true)
    val seriesStatus: String? = null,

    @XmlSerialName("series_image", "", "")
    @XmlElement(true)
    val seriesImage: String = "",

    @XmlSerialName("my_id", "", "")
    @XmlElement(true)
    val myId: String? = null,

    @XmlSerialName("my_watched_episodes", "", "")
    @XmlElement(true)
    val myWatchedEpisodes: String = "",

    @XmlSerialName("my_start_date", "", "")
    @XmlElement(true)
    val myStartDate: String = "",

    @XmlSerialName("my_finish_date", "", "")
    @XmlElement(true)
    val myFinishDate: String = "",

    @XmlSerialName("my_score", "", "")
    @XmlElement(true)
    val myScore: String = "",

    @XmlSerialName("my_status", "", "")
    @XmlElement(true)
    val myStatus: String = "",

    @XmlSerialName("my_comments", "", "")
    @XmlElement(true)
    val myComments: String = "",

    @XmlSerialName("my_times_watched", "", "")
    @XmlElement(true)
    val myTimesWatched: String = "",

    @XmlSerialName("my_tags", "", "")
    @XmlElement(true)
    val myTags: String = "",

    @XmlSerialName("my_rewatching", "", "")
    @XmlElement(true)
    val myRewatching: String = "",

    @XmlSerialName("my_last_updated", "", "")
    @XmlElement(true)
    val myLastUpdated: String? = null,

    @XmlSerialName("seijaku_anilist_id", "", "")
    @XmlElement(true)
    val seijakuAnilistId: String? = null,

    @XmlSerialName("seijaku_score", "", "")
    @XmlElement(true)
    val seijakuScore: String? = null,

    @XmlSerialName("seijaku_media_status", "", "")
    @XmlElement(true)
    val seijakuMediaStatus: String? = null,

    @XmlSerialName("seijaku_media_format", "", "")
    @XmlElement(true)
    val seijakuMediaFormat: String? = null,

    @XmlSerialName("seijaku_media_year", "", "")
    @XmlElement(true)
    val seijakuMediaYear: String? = null,

    @XmlSerialName("seijaku_genres", "", "")
    @XmlElement(true)
    val seijakuGenres: String? = null,

    @XmlSerialName("seijaku_studios", "", "")
    @XmlElement(true)
    val seijakuStudios: String? = null
)

@Serializable
@XmlSerialName("manga", "", "")
data class MangaEntry(
    @XmlSerialName("manga_mangadb_id", "", "")
    @XmlElement(true)
    val mangaMangadbId: String? = null,

    @XmlSerialName("series_mangadb_id", "", "")
    @XmlElement(true)
    val seriesMangadbId: String? = null,

    @XmlSerialName("manga_title", "", "")
    @XmlElement(true)
    val mangaTitle: String? = null,

    @XmlSerialName("series_title", "", "")
    @XmlElement(true)
    val seriesTitle: String? = null,

    @XmlSerialName("series_type", "", "")
    @XmlElement(true)
    val seriesType: String? = null,

    @XmlSerialName("manga_chapters", "", "")
    @XmlElement(true)
    val mangaChapters: String? = null,

    @XmlSerialName("series_chapters", "", "")
    @XmlElement(true)
    val seriesChapters: String? = null,

    @XmlSerialName("manga_volumes", "", "")
    @XmlElement(true)
    val mangaVolumes: String? = null,

    @XmlSerialName("series_volumes", "", "")
    @XmlElement(true)
    val seriesVolumes: String? = null,

    @XmlSerialName("series_status", "", "")
    @XmlElement(true)
    val seriesStatus: String? = null,

    @XmlSerialName("series_image", "", "")
    @XmlElement(true)
    val seriesImage: String = "",

    @XmlSerialName("my_id", "", "")
    @XmlElement(true)
    val myId: String? = null,

    @XmlSerialName("my_read_chapters", "", "")
    @XmlElement(true)
    val myReadChapters: String = "",

    @XmlSerialName("my_read_volumes", "", "")
    @XmlElement(true)
    val myReadVolumes: String = "",

    @XmlSerialName("my_start_date", "", "")
    @XmlElement(true)
    val myStartDate: String = "",

    @XmlSerialName("my_finish_date", "", "")
    @XmlElement(true)
    val myFinishDate: String = "",

    @XmlSerialName("my_score", "", "")
    @XmlElement(true)
    val myScore: String = "",

    @XmlSerialName("my_status", "", "")
    @XmlElement(true)
    val myStatus: String = "",

    @XmlSerialName("my_comments", "", "")
    @XmlElement(true)
    val myComments: String = "",

    @XmlSerialName("my_times_read", "", "")
    @XmlElement(true)
    val myTimesRead: String = "",

    @XmlSerialName("my_tags", "", "")
    @XmlElement(true)
    val myTags: String = "",

    @XmlSerialName("my_rereading", "", "")
    @XmlElement(true)
    val myRereading: String = "",

    @XmlSerialName("my_last_updated", "", "")
    @XmlElement(true)
    val myLastUpdated: String? = null,

    @XmlSerialName("seijaku_anilist_id", "", "")
    @XmlElement(true)
    val seijakuAnilistId: String? = null,

    @XmlSerialName("seijaku_score", "", "")
    @XmlElement(true)
    val seijakuScore: String? = null,

    @XmlSerialName("seijaku_media_status", "", "")
    @XmlElement(true)
    val seijakuMediaStatus: String? = null,

    @XmlSerialName("seijaku_media_format", "", "")
    @XmlElement(true)
    val seijakuMediaFormat: String? = null,

    @XmlSerialName("seijaku_media_year", "", "")
    @XmlElement(true)
    val seijakuMediaYear: String? = null,

    @XmlSerialName("seijaku_genres", "", "")
    @XmlElement(true)
    val seijakuGenres: String? = null,

    @XmlSerialName("seijaku_studios", "", "")
    @XmlElement(true)
    val seijakuStudios: String? = null
)
