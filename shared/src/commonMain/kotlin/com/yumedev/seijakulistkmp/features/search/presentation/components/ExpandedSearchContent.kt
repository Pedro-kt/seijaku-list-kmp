package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.presentation.SearchState
import com.yumedev.seijakulistkmp.features.search.presentation.SearchViewModel
import com.yumedev.seijakulistkmp.features.search.presentation.model.CharacterResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AdjustmentsHorizontal
import dev.seyfarth.tablericons.outlined.X
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.search_clear_all
import seijakulistkmp.shared.generated.resources.search_expanded_pane
import seijakulistkmp.shared.generated.resources.search_filters
import seijakulistkmp.shared.generated.resources.search_filters_active
import seijakulistkmp.shared.generated.resources.search_recent_scope
import seijakulistkmp.shared.generated.resources.search_recent_searches
import seijakulistkmp.shared.generated.resources.search_remove_recent
import seijakulistkmp.shared.generated.resources.search_results_pane
import seijakulistkmp.shared.generated.resources.search_type_selector

@Composable
fun ExpandedSearchContent(
    state: SearchState,
    results: ResultsUiState,
    onScopeChange: (SearchScope) -> Unit,
    onFiltersClick: () -> Unit,
    onRecentSearchClick: (RecentSearch) -> Unit,
    onRemoveRecentSearch: (RecentSearch) -> Unit,
    onClearRecentSearches: () -> Unit,
    onMediaClick: (MediaResultUi) -> Unit,
    onCharacterClick: (CharacterResultUi) -> Unit,
    onListClick: (MediaResultUi) -> Unit,
    onViewAll: (SearchScope) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val keyboard = LocalSoftwareKeyboardController.current
    val reduceMotion = LocalReduceMotion.current
    val showResults = state.query.trim().length >= SearchViewModel.MIN_QUERY_LENGTH
    val paneLabel = if (showResults) {
        stringResource(Res.string.search_results_pane)
    } else {
        stringResource(Res.string.search_expanded_pane)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .semantics { paneTitle = paneLabel }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = responsive.horizontalPadding, vertical = responsive.mediumSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ConnectedSelector(
                options = SearchScope.entries,
                selected = state.scope,
                label = { scopeLabel(it) },
                onSelect = onScopeChange,
                groupDescription = stringResource(Res.string.search_type_selector),
                modifier = Modifier.weight(1f)
            )
            AnimatedVisibility(
                visible = state.scope != SearchScope.CHARACTERS,
                enter = if (reduceMotion) EnterTransition.None else {
                    expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Start) +
                        fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                        scaleIn(MaterialTheme.motionScheme.defaultSpatialSpec(), initialScale = 0.6f)
                },
                exit = if (reduceMotion) ExitTransition.None else {
                    shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec(), shrinkTowards = Alignment.Start) +
                        fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                        scaleOut(MaterialTheme.motionScheme.fastSpatialSpec(), targetScale = 0.6f)
                }
            ) {
                val activeCount = state.filters.activeCount
                val filtersLabel = if (activeCount > 0) {
                    stringResource(Res.string.search_filters_active, activeCount)
                } else {
                    stringResource(Res.string.search_filters)
                }
                FilledTonalIconButton(
                    onClick = onFiltersClick,
                    modifier = Modifier
                        .padding(start = responsive.smallSpacing)
                        .semantics { contentDescription = filtersLabel }
                ) {
                    BadgedBox(badge = { if (activeCount > 0) Badge { Text("$activeCount") } }) {
                        Icon(TablerIcons.Outlined.AdjustmentsHorizontal, contentDescription = null)
                    }
                }
            }
        }

        if (showResults) {
            val listState = rememberLazyListState()
            LaunchedEffect(listState.isScrollInProgress) {
                if (listState.isScrollInProgress) keyboard?.hide()
            }
            SearchResultsList(
                results = results,
                query = state.query.trim(),
                listStatuses = state.listStatuses,
                onMediaClick = {
                    keyboard?.hide()
                    onMediaClick(it)
                },
                onCharacterClick = {
                    keyboard?.hide()
                    onCharacterClick(it)
                },
                onListClick = onListClick,
                onViewAll = onViewAll,
                onRetry = onRetry,
                onLoadMore = onLoadMore,
                listState = listState,
                contentPadding = PaddingValues(bottom = 24.dp)
            )
        } else {
            RecentSearchList(
                searches = state.recentSearches,
                onClick = onRecentSearchClick,
                onRemove = onRemoveRecentSearch,
                onClearAll = onClearRecentSearches
            )
        }
    }
}

@Composable
private fun RecentSearchList(
    searches: List<RecentSearch>,
    onClick: (RecentSearch) -> Unit,
    onRemove: (RecentSearch) -> Unit,
    onClearAll: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (searches.isNotEmpty()) {
            item(key = "recent_header") {
                SectionHeader(
                    title = stringResource(Res.string.search_recent_searches),
                    actionLabel = stringResource(Res.string.search_clear_all),
                    onAction = onClearAll,
                    modifier = Modifier.padding(vertical = responsive.smallPadding)
                )
            }
        }
        items(searches, key = { it.id }) { search ->
            val description = stringResource(Res.string.search_recent_scope, search.query, scopeLabel(search.scope))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(role = Role.Button) { onClick(search) }
                    .padding(start = responsive.horizontalPadding, end = responsive.smallPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                Icon(
                    imageVector = search.scope.icon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = search.query,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = description }
                )
                IconButton(onClick = { onRemove(search) }) {
                    Icon(
                        imageVector = TablerIcons.Outlined.X,
                        contentDescription = stringResource(Res.string.search_remove_recent, search.query)
                    )
                }
            }
        }
    }
}
