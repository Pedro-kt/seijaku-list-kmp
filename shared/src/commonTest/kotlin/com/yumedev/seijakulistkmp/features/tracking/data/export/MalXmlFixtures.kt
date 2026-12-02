package com.yumedev.seijakulistkmp.features.tracking.data.export

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus

object MalXmlFixtures {

    val malAnimeExport = """
        <?xml version="1.0" encoding="UTF-8" ?>
        <myanimelist>
          <myinfo>
            <user_id>1234567</user_id>
            <user_name>test_user</user_name>
            <user_export_type>1</user_export_type>
            <user_total_anime>2</user_total_anime>
            <user_total_watching>1</user_total_watching>
            <user_total_completed>1</user_total_completed>
            <user_total_onhold>0</user_total_onhold>
            <user_total_dropped>0</user_total_dropped>
            <user_total_plantowatch>0</user_total_plantowatch>
          </myinfo>

          <anime>
            <series_animedb_id>52991</series_animedb_id>
            <series_title><![CDATA[Sousou no Frieren]]></series_title>
            <series_type>TV</series_type>
            <series_episodes>28</series_episodes>
            <my_id>0</my_id>
            <my_watched_episodes>10</my_watched_episodes>
            <my_start_date>2024-01-05</my_start_date>
            <my_finish_date>0000-00-00</my_finish_date>
            <my_rated></my_rated>
            <my_score>9</my_score>
            <my_storage></my_storage>
            <my_storage_value>0.00</my_storage_value>
            <my_status>Watching</my_status>
            <my_comments><![CDATA[Best fantasy of the decade]]></my_comments>
            <my_times_watched>0</my_times_watched>
            <my_rewatch_value></my_rewatch_value>
            <my_priority>LOW</my_priority>
            <my_tags><![CDATA[fantasy]]></my_tags>
            <my_rewatching>0</my_rewatching>
            <my_rewatching_ep>0</my_rewatching_ep>
            <my_discuss>1</my_discuss>
            <my_sns>default</my_sns>
            <update_on_import>0</update_on_import>
          </anime>

          <anime>
            <series_animedb_id>1</series_animedb_id>
            <series_title><![CDATA[Cowboy Bebop]]></series_title>
            <series_type>TV</series_type>
            <series_episodes>26</series_episodes>
            <my_id>0</my_id>
            <my_watched_episodes>26</my_watched_episodes>
            <my_start_date>2020-03-01</my_start_date>
            <my_finish_date>2020-03-20</my_finish_date>
            <my_rated></my_rated>
            <my_score>10</my_score>
            <my_storage></my_storage>
            <my_storage_value>0.00</my_storage_value>
            <my_status>Completed</my_status>
            <my_comments><![CDATA[]]></my_comments>
            <my_times_watched>2</my_times_watched>
            <my_rewatch_value></my_rewatch_value>
            <my_priority>LOW</my_priority>
            <my_tags><![CDATA[]]></my_tags>
            <my_rewatching>0</my_rewatching>
            <my_rewatching_ep>0</my_rewatching_ep>
            <my_discuss>1</my_discuss>
            <my_sns>default</my_sns>
            <update_on_import>0</update_on_import>
          </anime>
        </myanimelist>
    """.trimIndent()

    val malMangaExport = """
        <?xml version="1.0" encoding="UTF-8" ?>
        <myanimelist>
          <myinfo>
            <user_id>1234567</user_id>
            <user_name>test_user</user_name>
            <user_export_type>2</user_export_type>
            <user_total_manga>1</user_total_manga>
            <user_total_reading>1</user_total_reading>
            <user_total_completed>0</user_total_completed>
            <user_total_onhold>0</user_total_onhold>
            <user_total_dropped>0</user_total_dropped>
            <user_total_plantoread>0</user_total_plantoread>
          </myinfo>

          <manga>
            <manga_mangadb_id>2</manga_mangadb_id>
            <manga_title><![CDATA[Berserk]]></manga_title>
            <manga_volumes>0</manga_volumes>
            <manga_chapters>0</manga_chapters>
            <my_id>0</my_id>
            <my_read_volumes>41</my_read_volumes>
            <my_read_chapters>370</my_read_chapters>
            <my_start_date>2019-05-10</my_start_date>
            <my_finish_date>0000-00-00</my_finish_date>
            <my_scanalation_group><![CDATA[]]></my_scanalation_group>
            <my_score>10</my_score>
            <my_storage></my_storage>
            <my_retail_volumes>0</my_retail_volumes>
            <my_status>Reading</my_status>
            <my_comments><![CDATA[]]></my_comments>
            <my_times_read>1</my_times_read>
            <my_tags><![CDATA[dark fantasy]]></my_tags>
            <my_priority>LOW</my_priority>
            <my_reread_value></my_reread_value>
            <my_rereading>NO</my_rereading>
            <my_discuss>YES</my_discuss>
            <my_sns>default</my_sns>
            <update_on_import>0</update_on_import>
          </manga>
        </myanimelist>
    """.trimIndent()

    val legacySeijakuAnimeExport = """
        <?xml version="1.0" encoding="UTF-8" ?>
        <myanimelist>
          <myinfo>
            <user_export_type>1</user_export_type>
            <user_total_anime>1</user_total_anime>
            <user_total_watching>1</user_total_watching>
            <user_total_completed>0</user_total_completed>
            <user_total_onhold>0</user_total_onhold>
            <user_total_dropped>0</user_total_dropped>
            <user_total_plantowatch>0</user_total_plantowatch>
          </myinfo>

          <anime>
            <series_animedb_id>154587</series_animedb_id>
            <series_title><![CDATA[Frieren: Beyond Journey's End]]></series_title>
            <series_synonyms><![CDATA[]]></series_synonyms>
            <series_type>0</series_type>
            <series_episodes>28</series_episodes>
            <series_status>1</series_status>
            <series_start>0000-00-00</series_start>
            <series_end>0000-00-00</series_end>
            <series_image><![CDATA[https://img.anili.st/frieren.jpg]]></series_image>
            <my_id>0</my_id>
            <my_watched_episodes>10</my_watched_episodes>
            <my_start_date>2024-01-05</my_start_date>
            <my_finish_date>0000-00-00</my_finish_date>
            <my_score>9</my_score>
            <my_status>Watching</my_status>
            <my_rewatching>0</my_rewatching>
            <my_rewatching_ep>0</my_rewatching_ep>
            <my_last_updated>1704412800</my_last_updated>
            <my_tags><![CDATA[Old note]]></my_tags>
          </anime>
        </myanimelist>
    """.trimIndent()

    val legacySeijakuMangaExport = """
        <?xml version="1.0" encoding="UTF-8" ?>
        <myanimelist>
          <myinfo>
            <user_export_type>2</user_export_type>
            <user_total_manga>1</user_total_manga>
            <user_total_reading>1</user_total_reading>
            <user_total_completed>0</user_total_completed>
            <user_total_onhold>0</user_total_onhold>
            <user_total_dropped>0</user_total_dropped>
            <user_total_plantoread>0</user_total_plantoread>
          </myinfo>

          <manga>
            <series_mangadb_id>30002</series_mangadb_id>
            <series_title><![CDATA[Berserk]]></series_title>
            <series_synonyms><![CDATA[]]></series_synonyms>
            <series_type>0</series_type>
            <series_chapters>0</series_chapters>
            <series_volumes>0</series_volumes>
            <series_status>1</series_status>
            <series_start>0000-00-00</series_start>
            <series_end>0000-00-00</series_end>
            <series_image><![CDATA[]]></series_image>
            <my_id>0</my_id>
            <my_read_chapters>370</my_read_chapters>
            <my_read_volumes>41</my_read_volumes>
            <my_start_date>0000-00-00</my_start_date>
            <my_finish_date>0000-00-00</my_finish_date>
            <my_score>10</my_score>
            <my_status>Reading</my_status>
            <my_rereading>0</my_rereading>
            <my_rereading_chap>0</my_rereading_chap>
            <my_last_updated>1704412800</my_last_updated>
            <my_tags><![CDATA[]]></my_tags>
          </manga>
        </myanimelist>
    """.trimIndent()

    fun entity(
        mediaId: Int,
        mediaType: MediaType = MediaType.ANIME,
        idMal: Int? = null,
        title: String = "Title $mediaId",
        status: MediaListStatus = MediaListStatus.CURRENT,
        progress: Int = 0,
        progressVolumes: Int? = null,
        notes: String? = null,
        score: Float? = null,
        repeatCount: Int = 0,
        updatedAt: Long = 1_704_412_800_000L,
        coverImage: String? = "https://img.anili.st/$mediaId.jpg",
        totalEpisodes: Int? = null,
        totalChapters: Int? = null,
        totalVolumes: Int? = null,
        mediaStatus: String? = "FINISHED",
        format: String? = "TV",
        startYear: Int? = 2023,
        genres: String? = "[\"Adventure\",\"Drama\"]",
        studios: String? = "[\"Madhouse\"]"
    ): MediaListEntryEntity = MediaListEntryEntity(
        id = 0,
        mediaId = mediaId,
        mediaType = mediaType.name,
        status = status.name,
        progress = progress,
        progressVolumes = progressVolumes,
        repeatCount = repeatCount,
        score = score,
        startDate = null,
        finishDate = null,
        notes = notes,
        priority = 0,
        createdAt = updatedAt,
        updatedAt = updatedAt,
        mediaTitle = title,
        mediaCoverImage = coverImage,
        mediaTotalEpisodes = totalEpisodes,
        mediaTotalChapters = totalChapters,
        mediaTotalVolumes = totalVolumes,
        mediaStatus = mediaStatus,
        mediaFormat = format,
        mediaStartYear = startYear,
        mediaGenres = genres,
        mediaStudios = studios,
        idMal = idMal
    )
}
