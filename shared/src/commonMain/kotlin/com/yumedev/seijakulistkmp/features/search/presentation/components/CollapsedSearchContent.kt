package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingMedia
import com.yumedev.seijakulistkmp.features.search.presentation.SearchState
import com.yumedev.seijakulistkmp.features.search.presentation.model.Genre
import com.yumedev.seijakulistkmp.features.search.presentation.model.MoodFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.QuickFilter
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.mood_subtitle
import seijakulistkmp.shared.generated.resources.mood_what_are_you_looking_for
import seijakulistkmp.shared.generated.resources.search_clear_all
import seijakulistkmp.shared.generated.resources.search_explore_by_genre
import seijakulistkmp.shared.generated.resources.search_recent_searches
import seijakulistkmp.shared.generated.resources.search_trending

@Composable
fun CollapsedSearchContent(
    state: SearchState,
    onQuickFilterClick: (QuickFilter) -> Unit,
    onTrendingClick: (TrendingMedia) -> Unit,
    onRetryTrending: () -> Unit,
    onRecentSearchClick: (RecentSearch) -> Unit,
    onRemoveRecentSearch: (RecentSearch) -> Unit,
    onClearRecentSearches: () -> Unit,
    onMoodClick: (MoodFilter) -> Unit,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = rememberLazyListState(),
        contentPadding = PaddingValues(top = responsive.mediumSpacing, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
    ) {
        item(key = "quick_actions") {
            QuickActionCards(mediaType = state.browseMediaType, onActionClick = onQuickFilterClick)
        }
        item(key = "trending") {
            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)) {
                SectionHeader(title = stringResource(Res.string.search_trending))
                TrendingSection(
                    state = state.trending,
                    onItemClick = onTrendingClick,
                    onRetry = onRetryTrending
                )
            }
        }
        if (state.recentSearches.isNotEmpty()) {
            item(key = "recent") {
                Column(verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)) {
                    SectionHeader(
                        title = stringResource(Res.string.search_recent_searches),
                        actionLabel = stringResource(Res.string.search_clear_all),
                        onAction = onClearRecentSearches
                    )
                    RecentSearchChips(
                        searches = state.recentSearches,
                        onClick = onRecentSearchClick,
                        onRemove = onRemoveRecentSearch
                    )
                }
            }
        }
        item(key = "moods") {
            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)) {
                SectionHeader(
                    title = stringResource(Res.string.mood_what_are_you_looking_for),
                    subtitle = stringResource(Res.string.mood_subtitle)
                )
                MoodCards(
                    moods = MoodFilter.available(state.browseMediaType),
                    onMoodClick = onMoodClick
                )
            }
        }
        item(key = "genres") {
            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)) {
                SectionHeader(title = stringResource(Res.string.search_explore_by_genre))
                GenreChips(genres = Genre.all(), onGenreClick = onGenreClick)
            }
        }
    }
}
