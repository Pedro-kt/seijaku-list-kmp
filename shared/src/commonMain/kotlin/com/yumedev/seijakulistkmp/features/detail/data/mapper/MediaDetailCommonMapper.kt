package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.features.detail.domain.model.ExternalLink
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaPeriodRanking
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaRecommendation
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaRelation
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaTag
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType

data class RankingInput(
    val rank: Int,
    val type: String?,
    val allTime: Boolean?,
    val season: String?,
    val year: Int?
)

data class RankingSummary(
    val rated: Int?,
    val popular: Int?,
    val period: MediaPeriodRanking?
)

data class TagInput(
    val name: String?,
    val rank: Int?,
    val isMediaSpoiler: Boolean?,
    val isGeneralSpoiler: Boolean?,
    val isAdult: Boolean?
)

data class RelationInput(
    val id: Int,
    val type: String?,
    val titleEnglish: String?,
    val titleRomaji: String?,
    val coverLarge: String?,
    val coverMedium: String?,
    val format: String?,
    val status: String?,
    val relationType: String?
)

data class RecommendationInput(
    val id: Int,
    val type: String?,
    val titleEnglish: String?,
    val titleRomaji: String?,
    val coverLarge: String?,
    val coverMedium: String?,
    val format: String?
)

data class ExternalLinkInput(
    val id: Int,
    val url: String?,
    val site: String?,
    val siteId: Int?,
    val type: String?,
    val language: String?,
    val color: String?,
    val icon: String?,
    val notes: String?,
    val isDisabled: Boolean?
)

object MediaDetailCommonMapper {

    const val RANK_TYPE_RATED = "RATED"
    const val RANK_TYPE_POPULAR = "POPULAR"

    private val relationOrder = listOf(
        "PREQUEL",
        "SEQUEL",
        "PARENT",
        "SIDE_STORY",
        "SPIN_OFF",
        "ADAPTATION",
        "SOURCE",
        "ALTERNATIVE",
        "SUMMARY",
        "COMPILATION",
        "CONTAINS",
        "CHARACTER",
        "OTHER"
    )

    private val demographicTags = listOf("Shounen", "Seinen", "Shoujo", "Josei", "Kids")
    private const val DEMOGRAPHIC_MIN_RANK = 60
    private val hexColor = Regex("^#?[0-9a-fA-F]{6}$")

    fun displayTitle(english: String?, romaji: String?, native: String?): String? =
        english?.takeIf { it.isNotBlank() }
            ?: romaji?.takeIf { it.isNotBlank() }
            ?: native?.takeIf { it.isNotBlank() }

    fun mediaType(raw: String?): MediaType? = when (raw) {
        "ANIME" -> MediaType.ANIME
        "MANGA" -> MediaType.MANGA
        else -> null
    }

    fun coverColor(raw: String?): String? {
        val value = raw?.trim() ?: return null
        if (!hexColor.matches(value)) return null
        return if (value.startsWith("#")) value.uppercase() else "#${value.uppercase()}"
    }

    fun rankings(inputs: List<RankingInput>): RankingSummary {
        val allTime = inputs.filter { it.allTime == true }
        val rated = allTime.filter { it.type == RANK_TYPE_RATED }.minOfOrNull { it.rank }
        val popular = allTime.filter { it.type == RANK_TYPE_POPULAR }.minOfOrNull { it.rank }

        val period = inputs
            .filter { it.allTime != true && it.year != null && it.type != null }
            .sortedWith(
                compareBy<RankingInput> { if (it.type == RANK_TYPE_RATED) 0 else 1 }
                    .thenBy { if (it.season != null) 0 else 1 }
                    .thenBy { it.rank }
            )
            .firstOrNull()
            ?.let { MediaPeriodRanking(rank = it.rank, type = it.type!!, season = it.season, year = it.year!!) }

        return RankingSummary(rated = rated, popular = popular, period = period)
    }

    fun tags(inputs: List<TagInput>): List<MediaTag> =
        inputs
            .filter { it.isAdult != true && !it.name.isNullOrBlank() }
            .sortedByDescending { it.rank ?: 0 }
            .map {
                MediaTag(
                    name = it.name!!,
                    rank = it.rank,
                    isSpoiler = it.isMediaSpoiler == true || it.isGeneralSpoiler == true
                )
            }
            .distinctBy { it.name }

    fun demographic(inputs: List<TagInput>): String? =
        inputs
            .filter { (it.rank ?: 0) > DEMOGRAPHIC_MIN_RANK }
            .mapNotNull { it.name }
            .firstOrNull { it in demographicTags }

    fun relations(inputs: List<RelationInput>, selfId: Int): List<MediaRelation> =
        inputs
            .filter { it.id != selfId }
            .mapNotNull { input ->
                val type = mediaType(input.type) ?: return@mapNotNull null
                val title = displayTitle(input.titleEnglish, input.titleRomaji, null) ?: return@mapNotNull null
                MediaRelation(
                    id = input.id,
                    type = type,
                    title = title,
                    coverImageUrl = input.coverLarge ?: input.coverMedium,
                    format = input.format,
                    status = input.status,
                    relationType = input.relationType ?: "OTHER"
                )
            }
            .distinctBy { it.id to it.type }
            .sortedBy { relation ->
                relationOrder.indexOf(relation.relationType).let { if (it < 0) relationOrder.size else it }
            }

    fun recommendations(inputs: List<RecommendationInput>, selfId: Int): List<MediaRecommendation> =
        inputs
            .filter { it.id != selfId }
            .mapNotNull { input ->
                val type = mediaType(input.type) ?: return@mapNotNull null
                val title = displayTitle(input.titleEnglish, input.titleRomaji, null) ?: return@mapNotNull null
                MediaRecommendation(
                    id = input.id,
                    type = type,
                    title = title,
                    coverImageUrl = input.coverLarge ?: input.coverMedium,
                    format = input.format
                )
            }
            .distinctBy { it.id to it.type }

    fun externalLinks(inputs: List<ExternalLinkInput>): List<ExternalLink> =
        inputs
            .filter { it.isDisabled != true && !it.url.isNullOrBlank() && !it.site.isNullOrBlank() }
            .map {
                ExternalLink(
                    id = it.id,
                    url = it.url,
                    site = it.site!!,
                    siteId = it.siteId,
                    type = it.type,
                    language = it.language,
                    color = coverColor(it.color),
                    icon = it.icon,
                    notes = it.notes
                )
            }
}
