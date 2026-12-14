package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.data.remote.graphql.GetAnimeDetailQuery
import com.yumedev.seijakulistkmp.features.detail.domain.model.Character
import com.yumedev.seijakulistkmp.features.detail.domain.model.Episode
import com.yumedev.seijakulistkmp.features.detail.domain.model.FuzzyDate
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.domain.model.NextAiringEpisode
import com.yumedev.seijakulistkmp.features.detail.domain.model.Trailer

fun GetAnimeDetailQuery.Media.toMediaDetail(): MediaDetail {
    val mainStudios = studios?.edges
        ?.filter { it?.isMain == true }
        ?.mapNotNull { it?.node?.name }
        ?.distinct()
        ?: emptyList()

    val allStudios = studios?.edges
        ?.mapNotNull { it?.node?.name }
        ?.distinct()
        ?: emptyList()

    val rankingSummary = MediaDetailCommonMapper.rankings(
        rankings.orEmpty().filterNotNull().map {
            RankingInput(
                rank = it.rank,
                type = it.type.rawValue,
                allTime = it.allTime,
                season = it.season?.rawValue,
                year = it.year
            )
        }
    )

    val tagInputs = tags.orEmpty().filterNotNull().map {
        TagInput(
            name = it.name,
            rank = it.rank,
            isMediaSpoiler = it.isMediaSpoiler,
            isGeneralSpoiler = it.isGeneralSpoiler,
            isAdult = it.isAdult
        )
    }

    val episodeList = EpisodeNumberParser.order(
        streamingEpisodes.orEmpty().filterNotNull().map { ep ->
            Episode(
                number = EpisodeNumberParser.parse(ep.title),
                title = ep.title,
                thumbnail = ep.thumbnail,
                url = ep.url,
                site = ep.site,
                duration = duration
            )
        }
    )

    return MediaDetail(
        id = id,
        type = MediaType.ANIME,
        title = MediaDetailCommonMapper.displayTitle(title?.english, title?.romaji, title?.native) ?: "",
        titleRomaji = title?.romaji,
        titleNative = title?.native,
        coverImageUrl = coverImage?.extraLarge ?: coverImage?.large,
        coverColor = MediaDetailCommonMapper.coverColor(coverImage?.color),
        bannerImageUrl = bannerImage,
        format = format?.rawValue,
        status = status?.rawValue,
        season = season?.rawValue,
        year = seasonYear ?: startDate?.year,
        source = source?.rawValue,
        countryOfOrigin = countryOfOrigin?.toString(),
        episodes = episodes,
        durationMinutes = duration,
        startDate = startDate?.let { FuzzyDate(it.year, it.month, it.day) },
        endDate = endDate?.let { FuzzyDate(it.year, it.month, it.day) },
        averageScore = averageScore?.toDouble(),
        meanScore = meanScore,
        popularity = popularity,
        favourites = favourites,
        rankingPosition = rankingSummary.rated,
        popularityPosition = rankingSummary.popular,
        periodRanking = rankingSummary.period,
        synopsis = SynopsisParser.parse(description),
        studio = mainStudios.firstOrNull(),
        studios = allStudios,
        mainStudios = mainStudios,
        genres = genres.orEmpty().filterNotNull(),
        tags = MediaDetailCommonMapper.tags(tagInputs),
        mainCharacters = characters?.edges.orEmpty().mapNotNull { edge ->
            val node = edge?.node ?: return@mapNotNull null
            Character(
                id = node.id,
                name = node.name?.full.orEmpty(),
                imageUrl = node.image?.large ?: node.image?.medium,
                role = edge.role?.rawValue.orEmpty()
            )
        },
        episodeList = episodeList,
        trailer = trailer?.let { t ->
            val trailerId = t.id
            val site = t.site
            if (trailerId.isNullOrBlank() || site.isNullOrBlank()) null
            else Trailer(id = trailerId, site = site, thumbnail = t.thumbnail)
        },
        externalLinks = MediaDetailCommonMapper.externalLinks(
            externalLinks.orEmpty().filterNotNull().map {
                ExternalLinkInput(
                    id = it.id,
                    url = it.url,
                    site = it.site,
                    siteId = it.siteId,
                    type = it.type?.rawValue,
                    language = it.language,
                    color = it.color,
                    icon = it.icon,
                    notes = it.notes,
                    isDisabled = it.isDisabled
                )
            }
        ),
        nextAiringEpisode = nextAiringEpisode?.let {
            NextAiringEpisode(
                episode = it.episode,
                airingAt = it.airingAt.toLong(),
                timeUntilAiring = it.timeUntilAiring.toLong()
            )
        },
        relations = MediaDetailCommonMapper.relations(
            relations?.edges.orEmpty().mapNotNull { edge ->
                val node = edge?.node ?: return@mapNotNull null
                RelationInput(
                    id = node.id,
                    type = node.type?.rawValue,
                    titleEnglish = node.title?.english,
                    titleRomaji = node.title?.romaji,
                    coverLarge = node.coverImage?.large,
                    coverMedium = node.coverImage?.medium,
                    format = node.format?.rawValue,
                    status = node.status?.rawValue,
                    relationType = edge.relationType?.rawValue
                )
            },
            selfId = id
        ),
        recommendations = MediaDetailCommonMapper.recommendations(
            recommendations?.edges.orEmpty().mapNotNull { edge ->
                val media = edge?.node?.mediaRecommendation ?: return@mapNotNull null
                RecommendationInput(
                    id = media.id,
                    type = media.type?.rawValue,
                    titleEnglish = media.title?.english,
                    titleRomaji = media.title?.romaji,
                    coverLarge = media.coverImage?.large,
                    coverMedium = media.coverImage?.medium,
                    format = media.format?.rawValue
                )
            },
            selfId = id
        ),
        idMal = idMal
    )
}
