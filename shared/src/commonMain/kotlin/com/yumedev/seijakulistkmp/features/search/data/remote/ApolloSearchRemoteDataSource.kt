package com.yumedev.seijakulistkmp.features.search.data.remote

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.Query
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.cacheInfo
import com.apollographql.apollo.cache.normalized.doNotStore
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.exception.ApolloNetworkException
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.error.GraphQLErrorException
import com.yumedev.seijakulistkmp.data.remote.graphql.GetAiringTodayAnimeQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.GetTrendingMediaQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.SearchAllQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.SearchCharacterQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.SearchMediaQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.fragment.SearchCharacterFields
import com.yumedev.seijakulistkmp.data.remote.graphql.fragment.SearchMediaFields
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaFormat as ApiMediaFormat
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaSeason as ApiMediaSeason
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaSort as ApiMediaSort
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaStatus as ApiMediaStatus
import com.yumedev.seijakulistkmp.data.remote.graphql.type.MediaType as ApiMediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterAppearance
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSortOrder
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchPage
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingMedia
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingResult
import com.yumedev.seijakulistkmp.features.search.domain.model.UnifiedSearchResult

class ApolloSearchRemoteDataSource(
    private val apolloClient: ApolloClient
) : SearchRemoteDataSource {

    override suspend fun searchMedia(
        params: MediaQueryParams,
        page: Int,
        perPage: Int
    ): SearchPage<MediaSearchResult> {
        val response = execute(
            SearchMediaQuery(
                page = Optional.present(page),
                perPage = Optional.present(perPage),
                type = Optional.presentIfNotNull(params.mediaType?.toApi()),
                search = Optional.presentIfNotNull(params.search),
                genres = params.genres.toOptionalList(),
                tags = params.tags.toOptionalList(),
                minEpisodes = Optional.presentIfNotNull(params.minEpisodes),
                season = Optional.presentIfNotNull(params.season?.let { ApiMediaSeason.valueOf(it.name) }),
                seasonYear = Optional.presentIfNotNull(params.seasonYear),
                status = Optional.presentIfNotNull(params.filters.status?.let { ApiMediaStatus.valueOf(it) }),
                format = Optional.presentIfNotNull(params.filters.format?.let { ApiMediaFormat.valueOf(it) }),
                minScore = Optional.presentIfNotNull(params.filters.minScore),
                sort = if (params.sort.isEmpty()) Optional.absent() else Optional.present(params.sort.map { it.toApi() }),
                isAdult = params.excludeAdult.toAdultOptional()
            )
        )
        val pageData = response.dataOrThrow().Page
        return SearchPage(
            items = pageData?.media.orEmpty().mapNotNull { it?.searchMediaFields?.toDomain() },
            page = pageData?.pageInfo?.currentPage ?: page,
            hasNextPage = pageData?.pageInfo?.hasNextPage ?: false,
            fromCache = response.isCacheHit()
        )
    }

    override suspend fun searchAll(
        query: String,
        filters: SearchFilters,
        perSection: Int,
        excludeAdult: Boolean
    ): UnifiedSearchResult {
        val response = execute(
            SearchAllQuery(
                search = query,
                perPage = Optional.present(perSection),
                status = Optional.presentIfNotNull(filters.status?.let { ApiMediaStatus.valueOf(it) }),
                format = Optional.presentIfNotNull(filters.format?.let { ApiMediaFormat.valueOf(it) }),
                minScore = Optional.presentIfNotNull(filters.minScore),
                isAdult = excludeAdult.toAdultOptional()
            )
        )
        val data = response.dataOrThrow()
        return UnifiedSearchResult(
            anime = data.anime?.media.orEmpty().mapNotNull { it?.searchMediaFields?.toDomain() },
            manga = data.manga?.media.orEmpty().mapNotNull { it?.searchMediaFields?.toDomain() },
            characters = data.characters?.characters.orEmpty().mapNotNull { it?.searchCharacterFields?.toDomain() },
            hasMoreAnime = data.anime?.pageInfo?.hasNextPage ?: false,
            hasMoreManga = data.manga?.pageInfo?.hasNextPage ?: false,
            hasMoreCharacters = data.characters?.pageInfo?.hasNextPage ?: false,
            fromCache = response.isCacheHit()
        )
    }

    override suspend fun searchCharacters(
        query: String,
        page: Int,
        perPage: Int
    ): SearchPage<CharacterSearchResult> {
        val response = execute(
            SearchCharacterQuery(
                search = query,
                page = Optional.present(page),
                perPage = Optional.present(perPage)
            )
        )
        val pageData = response.dataOrThrow().Page
        return SearchPage(
            items = pageData?.characters.orEmpty().mapNotNull { it?.searchCharacterFields?.toDomain() },
            page = pageData?.pageInfo?.currentPage ?: page,
            hasNextPage = pageData?.pageInfo?.hasNextPage ?: false,
            fromCache = response.isCacheHit()
        )
    }

    override suspend fun airingBetween(
        startEpochSeconds: Int,
        endEpochSeconds: Int,
        page: Int,
        perPage: Int
    ): SearchPage<MediaSearchResult> {
        val response = execute(
            GetAiringTodayAnimeQuery(
                airingAtGreater = Optional.present(startEpochSeconds),
                airingAtLesser = Optional.present(endEpochSeconds),
                page = Optional.present(page),
                perPage = Optional.present(perPage)
            )
        )
        val pageData = response.dataOrThrow().Page
        return SearchPage(
            items = pageData?.airingSchedules.orEmpty().mapNotNull { it?.media?.searchMediaFields?.toDomain() },
            page = pageData?.pageInfo?.currentPage ?: page,
            hasNextPage = pageData?.pageInfo?.hasNextPage ?: false,
            fromCache = response.isCacheHit()
        )
    }

    override suspend fun trending(
        mediaType: MediaType,
        perPage: Int,
        excludeAdult: Boolean
    ): TrendingResult {
        val response = execute(
            GetTrendingMediaQuery(
                type = Optional.present(mediaType.toApi()),
                perPage = Optional.present(perPage),
                isAdult = excludeAdult.toAdultOptional()
            )
        )
        val items = response.dataOrThrow().Page?.media.orEmpty().mapNotNull { media ->
            media ?: return@mapNotNull null
            TrendingMedia(
                id = media.id,
                mediaType = media.type?.toDomain() ?: mediaType,
                title = media.title?.english ?: media.title?.romaji ?: media.title?.native ?: "",
                coverUrl = media.coverImage?.large ?: media.coverImage?.medium ?: "",
                averageScore = media.averageScore,
                isAdult = media.isAdult ?: false
            )
        }
        return TrendingResult(items = items, fromCache = response.isCacheHit())
    }

    private suspend fun <D : Query.Data> execute(query: Query<D>): ApolloResponse<D> {
        return apolloClient.query(query)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .doNotStore(false)
            .execute()
    }

    private fun <D : Operation.Data> ApolloResponse<D>.dataOrThrow(): D {
        exception?.let { error ->
            val networkError = (listOf(error) + error.suppressedExceptions)
                .firstOrNull { it is ApolloNetworkException }
            throw networkError ?: error
        }
        errors?.firstOrNull()?.let { error ->
            throw GraphQLErrorException(error.message, 0)
        }
        return data ?: throw GraphQLErrorException("Empty response", 0)
    }

    private fun <D : Operation.Data> ApolloResponse<D>.isCacheHit(): Boolean =
        cacheInfo?.isCacheHit == true

    private fun List<String>.toOptionalList(): Optional<List<String?>?> =
        if (isEmpty()) Optional.absent() else Optional.present(this)

    private fun Boolean.toAdultOptional(): Optional<Boolean?> =
        if (this) Optional.present(false) else Optional.absent()

    private fun MediaType.toApi(): ApiMediaType = when (this) {
        MediaType.ANIME -> ApiMediaType.ANIME
        MediaType.MANGA -> ApiMediaType.MANGA
    }

    private fun ApiMediaType.toDomain(): MediaType? = when (this) {
        ApiMediaType.ANIME -> MediaType.ANIME
        ApiMediaType.MANGA -> MediaType.MANGA
        else -> null
    }

    private fun MediaSortOrder.toApi(): ApiMediaSort = when (this) {
        MediaSortOrder.SEARCH_MATCH -> ApiMediaSort.SEARCH_MATCH
        MediaSortOrder.POPULARITY_DESC -> ApiMediaSort.POPULARITY_DESC
        MediaSortOrder.TRENDING_DESC -> ApiMediaSort.TRENDING_DESC
        MediaSortOrder.SCORE_DESC -> ApiMediaSort.SCORE_DESC
    }

    private fun SearchMediaFields.toDomain(): MediaSearchResult? {
        val domainType = type?.toDomain() ?: return null
        return MediaSearchResult(
            id = id,
            idMal = idMal,
            mediaType = domainType,
            title = title?.english ?: title?.romaji ?: title?.native ?: "",
            nativeTitle = title?.native,
            coverUrl = coverImage?.large ?: coverImage?.medium ?: "",
            averageScore = averageScore,
            year = seasonYear ?: startDate?.year,
            format = format?.rawValue,
            status = status?.rawValue,
            episodes = episodes,
            chapters = chapters,
            volumes = volumes,
            genres = genres?.filterNotNull().orEmpty(),
            isAdult = isAdult ?: false
        )
    }

    private fun SearchCharacterFields.toDomain(): CharacterSearchResult {
        val nodes = media?.nodes.orEmpty()
        val edges = media?.edges.orEmpty()
        val appearances = nodes.mapIndexedNotNull { index, node ->
            node ?: return@mapIndexedNotNull null
            CharacterAppearance(
                mediaId = node.id,
                title = node.title?.english ?: node.title?.romaji ?: "",
                mediaType = node.type?.toDomain(),
                role = edges.getOrNull(index)?.characterRole?.rawValue
            )
        }
        return CharacterSearchResult(
            id = id,
            name = name?.full ?: name?.native ?: "",
            nativeName = name?.native,
            imageUrl = image?.large ?: image?.medium ?: "",
            appearances = appearances
        )
    }
}
