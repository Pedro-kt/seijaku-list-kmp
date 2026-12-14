package com.yumedev.seijakulistkmp.features.detail.presentation.mapper

import androidx.compose.ui.graphics.Color
import com.yumedev.seijakulistkmp.features.detail.domain.model.FuzzyDate
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.model.*
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.DetailFormatters
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.EpisodeFavorites

fun MediaDetail.toUiModel(
    strings: DetailStrings,
    primaryColor: Color
): MediaDetailUiModel {

    val statusText = status?.let { statusLabel(it, type, strings) }
    val formatText = format?.let { strings.formatLabels[it.uppercase()] ?: it }

    val heroMetadata = DetailFormatters.joinMetadata(
        listOf(
            formatText,
            seasonYearLabel(
                season = season.takeIf { type == MediaType.ANIME },
                year = year,
                seasonLabels = strings.seasonLabels
            ),
            statusText
        )
    )

    val stats = buildStats(strings)

    val charactersUi = mainCharacters.map { character ->
        CharacterUiModel(
            id = character.id,
            name = character.name,
            imageUrl = character.imageUrl,
            roleText = when (character.role) {
                "MAIN" -> strings.characterRoleMain
                "SUPPORTING" -> strings.characterRoleSupporting
                else -> character.role
            }
        )
    }

    val externalLinksUi = externalLinks.map { link ->
        val bgColor = link.color?.let { colorString ->
            DetailFormatters.parseHexColor(colorString, primaryColor)
        } ?: primaryColor

        ExternalLinkUiModel(
            id = link.id,
            url = link.url,
            siteName = link.site,
            backgroundColor = bgColor,
            textColor = DetailFormatters.getContrastingTextColor(bgColor),
            iconUrl = link.icon,
            isStreaming = link.type == "STREAMING"
        )
    }

    val episodesUi = episodeList.mapIndexed { index, episode ->
        EpisodeUiModel(
            key = EpisodeFavorites.key(episode.number, index),
            displayNumber = episode.number,
            title = episode.title?.takeIf { it.isNotBlank() },
            thumbnail = episode.thumbnail,
            url = episode.url,
            site = episode.site,
            isFavorite = episode.isFavorite
        )
    }

    val trailerUi = trailer?.let {
        TrailerUiModel(
            id = it.id,
            site = it.site,
            thumbnail = it.thumbnail
        )
    }

    val informationItems = buildInformationItems(formatText, strings)

    val tagsUi = tags.map { tag ->
        TagUiModel(
            name = tag.name,
            relevance = tag.rank?.takeIf { it > 0 }?.let { "$it%" },
            isSpoiler = tag.isSpoiler
        )
    }

    return MediaDetailUiModel(
        id = id,
        title = title,
        titleNative = titleNative?.takeIf { it.isNotBlank() && it != title && it != titleRomaji },
        coverImageUrl = coverImageUrl,
        bannerImageUrl = bannerImageUrl,
        type = type,
        status = status,
        heroMetadata = heroMetadata,
        stats = stats,
        nextAiringEpisode = nextAiringEpisode?.episode,
        nextAiringAt = nextAiringEpisode?.airingAt,
        synopsis = synopsis,
        informationItems = informationItems,
        genres = genres,
        tags = tagsUi,
        relations = relations.map { relation ->
            MediaCardUiModel(
                id = relation.id,
                type = relation.type,
                title = relation.title,
                coverImageUrl = relation.coverImageUrl,
                label = relation.format?.let { strings.formatLabels[it.uppercase()] ?: it },
                badge = strings.relationLabels[relation.relationType.uppercase()],
                badgeTone = strings.relationLabels[relation.relationType.uppercase()]?.let {
                    relationBadgeTone(relation.relationType)
                }
            )
        },
        recommendations = recommendations.map { recommendation ->
            MediaCardUiModel(
                id = recommendation.id,
                type = recommendation.type,
                title = recommendation.title,
                coverImageUrl = recommendation.coverImageUrl,
                label = recommendation.format?.let { strings.formatLabels[it.uppercase()] ?: it }
            )
        },
        characters = charactersUi,
        externalLinks = externalLinksUi,
        episodesList = episodesUi,
        totalEpisodes = episodes,
        totalChapters = chapters,
        totalVolumes = volumes,
        trailer = trailerUi,
        isFavorite = isFavorite,
        isInList = isInList
    )
}

private fun statusLabel(status: String, type: MediaType, strings: DetailStrings): String {
    val isManga = type == MediaType.MANGA
    return when (status.uppercase()) {
        "FINISHED" -> strings.statusFinished
        "RELEASING" -> if (isManga) strings.statusPublishing else strings.statusAiring
        "NOT_YET_RELEASED" -> if (isManga) strings.statusNotYetReleased else strings.statusNotYetAired
        "CANCELLED" -> strings.statusCancelled
        "HIATUS" -> strings.statusHiatus
        else -> status
    }
}

private fun seasonYearLabel(season: String?, year: Int?, seasonLabels: Map<String, String>): String? {
    val seasonText = season?.let { seasonLabels[it.uppercase()] }
    return DetailFormatters.joinMetadata(listOf(seasonText, year?.toString()), separator = " ")
        .takeIf { it.isNotBlank() }
}

private fun MediaDetail.buildStats(strings: DetailStrings): DetailStatsUiModel? {
    val period = periodRanking?.let { ranking ->
        val context = seasonYearLabel(ranking.season, ranking.year, strings.seasonLabels) ?: ranking.year.toString()
        val template = if (ranking.type == "POPULAR") strings.periodRankPopular else strings.periodRankRated
        template.replace("%1\$d", ranking.rank.toString()).replace("%2\$s", context)
    }
    val stats = DetailStatsUiModel(
        averageScore = averageScore?.let { DetailFormatters.formatScore(it) },
        averageScoreFraction = averageScore?.let { (it / 100.0).toFloat().coerceIn(0f, 1f) },
        ranking = rankingPosition?.let { "#$it" },
        periodRanking = period,
        popularity = popularityPosition?.let { "#$it" },
        favourites = favourites?.takeIf { it > 0 }?.let { DetailFormatters.formatVotes(it, strings.favouritesLabel) }
    )
    val empty = stats.averageScore == null && stats.ranking == null && stats.periodRanking == null &&
        stats.popularity == null && stats.favourites == null
    return stats.takeUnless { empty }
}

private fun MediaDetail.buildInformationItems(
    formatText: String?,
    strings: DetailStrings
): List<InformationItemUiModel> {
    val isAnime = type == MediaType.ANIME
    val entries = buildList<Pair<String, String?>> {
        add(strings.infoFormat to formatText)
        if (isAnime) {
            add(strings.infoEpisodes to episodes?.toString())
            add(strings.infoDuration to durationMinutes?.takeIf { it > 0 }?.let {
                strings.durationMinutes.replace("%1\$d", it.toString())
            })
        } else {
            add(strings.infoChapters to chapters?.toString())
            add(strings.infoVolumes to volumes?.toString())
        }
        add(strings.infoStartDate to startDate?.let { formatFuzzyDate(it, strings.monthNames) })
        add(strings.infoEndDate to endDate?.let { formatFuzzyDate(it, strings.monthNames) })
        if (isAnime) {
            add(strings.infoSeason to seasonYearLabel(season, year, strings.seasonLabels).takeIf { season != null })
        }
        add(strings.infoSource to source?.let { sourceLabel(it, strings.sourceLabels) })
        if (isAnime) {
            add(strings.infoStudio to studio)
        } else {
            add(strings.infoAuthor to author)
            add(strings.infoArt to artist?.takeIf { it != author })
            add(strings.infoDemographic to demographic)
            add(strings.infoCountry to countryOfOrigin?.let { strings.countryLabels[it.uppercase()] ?: it })
        }
    }
    return entries.mapNotNull { (label, value) ->
        value?.takeIf { it.isNotBlank() }?.let { InformationItemUiModel(label, it) }
    }
}

private fun sourceLabel(raw: String, labels: Map<String, String>): String =
    labels[raw.uppercase()] ?: raw.lowercase().split('_').joinToString(" ").replaceFirstChar { it.uppercase() }

private fun formatFuzzyDate(date: FuzzyDate, monthNames: List<String>): String? {
    val monthName = date.month?.let { monthNames.getOrNull(it - 1) }
    return listOfNotNull(monthName, date.year?.toString())
        .joinToString(" ")
        .takeIf { it.isNotBlank() }
}

internal fun relationBadgeTone(relationType: String): MediaCardBadgeTone = when (relationType.uppercase()) {
    "PREQUEL", "SEQUEL", "PARENT" -> MediaCardBadgeTone.PRIMARY
    "SIDE_STORY", "SPIN_OFF", "ALTERNATIVE" -> MediaCardBadgeTone.SECONDARY
    "ADAPTATION", "SOURCE" -> MediaCardBadgeTone.TERTIARY
    else -> MediaCardBadgeTone.NEUTRAL
}
