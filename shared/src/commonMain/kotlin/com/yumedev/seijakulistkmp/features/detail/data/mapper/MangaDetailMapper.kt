package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.data.remote.graphql.GetMangaDetailQuery
import com.yumedev.seijakulistkmp.features.detail.domain.model.Character
import com.yumedev.seijakulistkmp.features.detail.domain.model.FuzzyDate
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType

fun GetMangaDetailQuery.Media.toMediaDetail(): MediaDetail {
    val staffEdges = staff?.edges.orEmpty().filterNotNull()

    val author = staffEdges
        .filter {
            it.role?.contains("Story", ignoreCase = true) == true ||
                it.role?.contains("Original Creator", ignoreCase = true) == true
        }
        .firstNotNullOfOrNull { it.node?.name?.full }

    val artist = staffEdges
        .filter { it.role?.contains("Art", ignoreCase = true) == true }
        .firstNotNullOfOrNull { it.node?.name?.full }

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

    return MediaDetail(
        id = id,
        type = MediaType.MANGA,
        title = MediaDetailCommonMapper.displayTitle(title?.english, title?.romaji, title?.native) ?: "",
        titleRomaji = title?.romaji,
        titleNative = title?.native,
        coverImageUrl = coverImage?.extraLarge ?: coverImage?.large,
        coverColor = MediaDetailCommonMapper.coverColor(coverImage?.color),
        bannerImageUrl = bannerImage,
        format = format?.rawValue,
        status = status?.rawValue,
        year = startDate?.year,
        source = source?.rawValue,
        countryOfOrigin = countryOfOrigin?.toString(),
        demographic = MediaDetailCommonMapper.demographic(tagInputs),
        chapters = chapters,
        volumes = volumes,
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
        author = author,
        artist = artist,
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
