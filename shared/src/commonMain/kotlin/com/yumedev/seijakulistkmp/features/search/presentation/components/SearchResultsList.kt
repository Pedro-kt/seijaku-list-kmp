package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ListKey
import com.yumedev.seijakulistkmp.features.search.presentation.model.CharacterResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.ResultsUiState
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.nav_anime
import seijakulistkmp.shared.generated.resources.nav_manga
import seijakulistkmp.shared.generated.resources.search_filter_characters
import seijakulistkmp.shared.generated.resources.search_results_count
import seijakulistkmp.shared.generated.resources.search_scope_all
import seijakulistkmp.shared.generated.resources.search_view_all
import seijakulistkmp.shared.generated.resources.search_view_all_section

private const val LOAD_MORE_THRESHOLD = 6

@Composable
fun SearchResultsList(
    results: ResultsUiState,
    query: String?,
    listStatuses: Map<ListKey, MediaListStatus>,
    onMediaClick: (MediaResultUi) -> Unit,
    onCharacterClick: (CharacterResultUi) -> Unit,
    onListClick: (MediaResultUi) -> Unit,
    onViewAll: (SearchScope) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    header: (LazyListScope.() -> Unit)? = null
) {
    if (results is ResultsUiState.Paged) {
        val shouldLoadMore by remember(listState) {
            derivedStateOf {
                val info = listState.layoutInfo
                val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
                info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - LOAD_MORE_THRESHOLD
            }
        }
        LaunchedEffect(listState, results.hasNextPage) {
            snapshotFlow { shouldLoadMore }
                .distinctUntilChanged()
                .filter { it }
                .collect { onLoadMore() }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding
    ) {
        header?.invoke(this)
        when (results) {
            ResultsUiState.Idle -> Unit
            ResultsUiState.Loading -> item(key = "loading") { SearchLoadingState() }
            ResultsUiState.Empty -> item(key = "empty") { SearchEmptyState(query = query) }
            is ResultsUiState.Error -> item(key = "error") {
                SearchErrorState(errorType = results.errorType, onRetry = onRetry)
            }
            is ResultsUiState.Sections -> sections(
                results = results,
                listStatuses = listStatuses,
                onMediaClick = onMediaClick,
                onCharacterClick = onCharacterClick,
                onListClick = onListClick,
                onViewAll = onViewAll
            )
            is ResultsUiState.Paged -> paged(
                results = results,
                listStatuses = listStatuses,
                onMediaClick = onMediaClick,
                onCharacterClick = onCharacterClick,
                onListClick = onListClick,
                onLoadMore = onLoadMore
            )
        }
    }
}

private fun LazyListScope.sections(
    results: ResultsUiState.Sections,
    listStatuses: Map<ListKey, MediaListStatus>,
    onMediaClick: (MediaResultUi) -> Unit,
    onCharacterClick: (CharacterResultUi) -> Unit,
    onListClick: (MediaResultUi) -> Unit,
    onViewAll: (SearchScope) -> Unit
) {
    if (results.fromCache) {
        item(key = "cached") { CachedResultsNotice(modifier = Modifier.padding(vertical = 8.dp)) }
    }
    mediaSection(
        key = "anime",
        items = results.anime,
        hasMore = results.hasMoreAnime,
        scope = SearchScope.ANIME,
        listStatuses = listStatuses,
        onMediaClick = onMediaClick,
        onListClick = onListClick,
        onViewAll = onViewAll
    )
    mediaSection(
        key = "manga",
        items = results.manga,
        hasMore = results.hasMoreManga,
        scope = SearchScope.MANGA,
        listStatuses = listStatuses,
        onMediaClick = onMediaClick,
        onListClick = onListClick,
        onViewAll = onViewAll
    )
    if (results.characters.isNotEmpty()) {
        item(key = "header_characters") {
            SectionTitle(scope = SearchScope.CHARACTERS, hasMore = results.hasMoreCharacters, onViewAll = onViewAll)
        }
        items(results.characters, key = { "character_${it.id}" }) { character ->
            CharacterResultCard(item = character, onClick = { onCharacterClick(character) })
            ResultDivider()
        }
    }
    item(key = "bottom_space") { Spacer(Modifier.height(24.dp)) }
}

private fun LazyListScope.mediaSection(
    key: String,
    items: List<MediaResultUi>,
    hasMore: Boolean,
    scope: SearchScope,
    listStatuses: Map<ListKey, MediaListStatus>,
    onMediaClick: (MediaResultUi) -> Unit,
    onListClick: (MediaResultUi) -> Unit,
    onViewAll: (SearchScope) -> Unit
) {
    if (items.isEmpty()) return
    item(key = "header_$key") {
        SectionTitle(scope = scope, hasMore = hasMore, onViewAll = onViewAll)
    }
    items(items, key = { "${key}_${it.id}" }) { media ->
        MediaResultCard(
            item = media,
            listStatus = listStatuses[ListKey(media.id, media.mediaType)],
            onClick = { onMediaClick(media) },
            onListClick = { onListClick(media) }
        )
        ResultDivider()
    }
}

@Composable
private fun SectionTitle(
    scope: SearchScope,
    hasMore: Boolean,
    onViewAll: (SearchScope) -> Unit
) {
    val title = scopeLabel(scope)
    SectionHeader(
        title = title,
        modifier = Modifier.padding(top = ResponsiveTheme.values.largePadding),
        actionLabel = if (hasMore) stringResource(Res.string.search_view_all) else null,
        actionDescription = stringResource(Res.string.search_view_all_section, title),
        onAction = if (hasMore) ({ onViewAll(scope) }) else null
    )
}

private fun LazyListScope.paged(
    results: ResultsUiState.Paged,
    listStatuses: Map<ListKey, MediaListStatus>,
    onMediaClick: (MediaResultUi) -> Unit,
    onCharacterClick: (CharacterResultUi) -> Unit,
    onListClick: (MediaResultUi) -> Unit,
    onLoadMore: () -> Unit
) {
    if (results.fromCache) {
        item(key = "cached") { CachedResultsNotice(modifier = Modifier.padding(vertical = 8.dp)) }
    }
    item(key = "count") {
        val responsive = ResponsiveTheme.values
        Text(
            text = stringResource(Res.string.search_results_count, results.itemCount),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(horizontal = responsive.horizontalPadding, vertical = responsive.mediumPadding)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
    items(results.media, key = { "media_${it.mediaType}_${it.id}" }) { media ->
        MediaResultCard(
            item = media,
            listStatus = listStatuses[ListKey(media.id, media.mediaType)],
            onClick = { onMediaClick(media) },
            onListClick = { onListClick(media) }
        )
        ResultDivider()
    }
    items(results.characters, key = { "character_${it.id}" }) { character ->
        CharacterResultCard(item = character, onClick = { onCharacterClick(character) })
        ResultDivider()
    }
    if (results.hasNextPage || results.loadMoreError != null) {
        item(key = "footer") {
            LoadMoreFooter(
                isLoading = results.isLoadingMore,
                error = results.loadMoreError,
                onRetry = onLoadMore
            )
        }
    }
}

@Composable
private fun ResultDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = ResponsiveTheme.values.horizontalPadding),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
fun scopeLabel(scope: SearchScope): String = when (scope) {
    SearchScope.ALL -> stringResource(Res.string.search_scope_all)
    SearchScope.ANIME -> stringResource(Res.string.nav_anime)
    SearchScope.MANGA -> stringResource(Res.string.nav_manga)
    SearchScope.CHARACTERS -> stringResource(Res.string.search_filter_characters)
}

fun SearchScope.toMediaType(): MediaType? = when (this) {
    SearchScope.ANIME -> MediaType.ANIME
    SearchScope.MANGA -> MediaType.MANGA
    else -> null
}
