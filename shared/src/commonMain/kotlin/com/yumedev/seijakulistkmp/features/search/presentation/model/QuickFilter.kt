package com.yumedev.seijakulistkmp.features.search.presentation.model

import androidx.compose.runtime.Composable
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.AnimeSeason
import com.yumedev.seijakulistkmp.features.search.domain.model.QuickSearchKind
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*

sealed class QuickFilter {
    data object CurrentSeason : QuickFilter()
    data object AiringToday : QuickFilter()
    data object Top100 : QuickFilter()
    data object Random : QuickFilter()
    data object Publishing : QuickFilter()
    data object Popular : QuickFilter()

    companion object {
        fun forMediaType(mediaType: MediaType): List<QuickFilter> = when (mediaType) {
            MediaType.ANIME -> listOf(CurrentSeason, AiringToday, Top100, Random)
            MediaType.MANGA -> listOf(Publishing, Top100, Popular, Random)
        }
    }
}

@Composable
fun QuickFilter.toLabel(): String = when (this) {
    QuickFilter.CurrentSeason -> stringResource(Res.string.quick_filter_current_season)
    QuickFilter.AiringToday -> stringResource(Res.string.quick_filter_airing_today)
    QuickFilter.Top100 -> stringResource(Res.string.quick_filter_top_100)
    QuickFilter.Random -> stringResource(Res.string.quick_filter_random)
    QuickFilter.Publishing -> stringResource(Res.string.quick_filter_publishing)
    QuickFilter.Popular -> stringResource(Res.string.quick_filter_popular)
}

@Composable
fun QuickFilter.toSubtitle(season: AnimeSeason, year: Int, mediaType: MediaType): String = when (this) {
    QuickFilter.CurrentSeason -> "${season.toLabel()} $year"
    QuickFilter.AiringToday -> stringResource(Res.string.quick_filter_airing_today_subtitle)
    QuickFilter.Top100 -> stringResource(Res.string.quick_filter_top_100_subtitle)
    QuickFilter.Random -> stringResource(Res.string.quick_filter_random_subtitle)
    QuickFilter.Publishing -> stringResource(Res.string.quick_filter_publishing_subtitle)
    QuickFilter.Popular -> if (mediaType == MediaType.MANGA) {
        stringResource(Res.string.quick_filter_popular_manga_subtitle)
    } else {
        stringResource(Res.string.quick_filter_popular_anime_subtitle)
    }
}

@Composable
fun AnimeSeason.toLabel(): String = when (this) {
    AnimeSeason.WINTER -> stringResource(Res.string.season_winter)
    AnimeSeason.SPRING -> stringResource(Res.string.season_spring)
    AnimeSeason.SUMMER -> stringResource(Res.string.season_summer)
    AnimeSeason.FALL -> stringResource(Res.string.season_fall)
}

fun QuickFilter.toKind(): QuickSearchKind = when (this) {
    QuickFilter.CurrentSeason -> QuickSearchKind.CURRENT_SEASON
    QuickFilter.AiringToday -> QuickSearchKind.AIRING_TODAY
    QuickFilter.Top100 -> QuickSearchKind.TOP
    QuickFilter.Random -> QuickSearchKind.RANDOM
    QuickFilter.Publishing -> QuickSearchKind.RELEASING
    QuickFilter.Popular -> QuickSearchKind.POPULAR
}

fun QuickSearchKind.toQuickFilter(): QuickFilter = when (this) {
    QuickSearchKind.CURRENT_SEASON -> QuickFilter.CurrentSeason
    QuickSearchKind.AIRING_TODAY -> QuickFilter.AiringToday
    QuickSearchKind.TOP -> QuickFilter.Top100
    QuickSearchKind.RANDOM -> QuickFilter.Random
    QuickSearchKind.RELEASING -> QuickFilter.Publishing
    QuickSearchKind.POPULAR -> QuickFilter.Popular
}

fun QuickFilter.toRequest(mediaType: MediaType = MediaType.ANIME): SearchRequest =
    SearchRequest.Quick(kind = toKind(), mediaType = mediaType)
