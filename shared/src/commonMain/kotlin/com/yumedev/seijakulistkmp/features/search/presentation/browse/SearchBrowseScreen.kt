package com.yumedev.seijakulistkmp.features.search.presentation.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.ui.components.TopBarButton
import com.yumedev.seijakulistkmp.ui.components.TopBarButtonPosition
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.utils.rememberToastManager
import com.yumedev.seijakulistkmp.features.character.presentation.CharacterScreen
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailScreen
import com.yumedev.seijakulistkmp.features.search.domain.model.QuickSearchKind
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.model.resultMediaType
import com.yumedev.seijakulistkmp.features.search.presentation.components.AddToListSheetHost
import com.yumedev.seijakulistkmp.features.search.presentation.components.FilterFormatSet
import com.yumedev.seijakulistkmp.features.search.presentation.components.SearchFilterBottomSheet
import com.yumedev.seijakulistkmp.features.search.presentation.components.SearchResultsList
import com.yumedev.seijakulistkmp.features.search.presentation.components.scopeLabel
import com.yumedev.seijakulistkmp.features.search.presentation.components.toDetailMediaType
import com.yumedev.seijakulistkmp.features.search.presentation.model.Genre
import com.yumedev.seijakulistkmp.features.search.presentation.model.MoodFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.QuickFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.toApiValue
import com.yumedev.seijakulistkmp.features.search.presentation.model.toKind
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import com.yumedev.seijakulistkmp.features.search.presentation.model.toQuickFilter
import com.yumedev.seijakulistkmp.ui.components.CollapsingTitleMetrics
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBarDefaults
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AdjustmentsHorizontal
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.search_back
import seijakulistkmp.shared.generated.resources.search_filters
import seijakulistkmp.shared.generated.resources.search_filters_active

enum class BrowseSource {
    TEXT,
    MOOD,
    GENRE,
    QUICK,
    MEDIA_GENRE,
    MEDIA_TAG
}

class SearchBrowseScreen(
    private val source: BrowseSource,
    private val value: String,
    private val mediaType: MediaType = MediaType.ANIME,
    private val scope: SearchScope = SearchScope.ANIME,
    private val status: String? = null,
    private val format: String? = null,
    private val minScore: Int? = null
) : Screen {

    override val key: ScreenKey = uniqueScreenKey

    companion object {
        fun quick(filter: QuickFilter, mediaType: MediaType): SearchBrowseScreen =
            SearchBrowseScreen(source = BrowseSource.QUICK, value = filter.toKind().name, mediaType = mediaType)

        fun mood(mood: MoodFilter, mediaType: MediaType): SearchBrowseScreen =
            SearchBrowseScreen(source = BrowseSource.MOOD, value = mood.name, mediaType = mediaType)

        fun genre(genre: Genre, mediaType: MediaType): SearchBrowseScreen =
            SearchBrowseScreen(source = BrowseSource.GENRE, value = genre.name, mediaType = mediaType)

        fun mediaGenre(genre: String, mediaType: MediaType): SearchBrowseScreen =
            SearchBrowseScreen(source = BrowseSource.MEDIA_GENRE, value = genre, mediaType = mediaType)

        fun mediaTag(tag: String, mediaType: MediaType): SearchBrowseScreen =
            SearchBrowseScreen(source = BrowseSource.MEDIA_TAG, value = tag, mediaType = mediaType)

        fun text(query: String, scope: SearchScope, filters: SearchFilters): SearchBrowseScreen =
            SearchBrowseScreen(
                source = BrowseSource.TEXT,
                value = query,
                scope = scope,
                status = filters.status,
                format = filters.format,
                minScore = filters.minScore
            )
    }

    private fun request(): SearchRequest {
        val filters = SearchFilters(status = status, format = format, minScore = minScore)
        return when (source) {
            BrowseSource.TEXT -> SearchRequest.Text(query = value, scope = scope, filters = filters)
            BrowseSource.MOOD -> MoodFilter.valueOf(value).toRequest(mediaType)
            BrowseSource.GENRE -> SearchRequest.Genres(
                genres = listOf(Genre.valueOf(value).toApiValue()),
                tags = emptyList(),
                mediaType = mediaType
            )
            BrowseSource.QUICK -> SearchRequest.Quick(kind = QuickSearchKind.valueOf(value), mediaType = mediaType)
            BrowseSource.MEDIA_GENRE -> SearchRequest.Genres(genres = listOf(value), tags = emptyList(), mediaType = mediaType)
            BrowseSource.MEDIA_TAG -> SearchRequest.Genres(genres = emptyList(), tags = listOf(value), mediaType = mediaType)
        }
    }

    @Composable
    private fun title(): String = when (source) {
        BrowseSource.TEXT -> value
        BrowseSource.MOOD -> stringResource(MoodFilter.valueOf(value).titleRes)
        BrowseSource.GENRE -> Genre.valueOf(value).toLabel()
        BrowseSource.QUICK -> QuickSearchKind.valueOf(value).toQuickFilter().toLabel()
        BrowseSource.MEDIA_GENRE, BrowseSource.MEDIA_TAG -> value
    }

    @Composable
    private fun subtitle(request: SearchRequest): String? = when (source) {
        BrowseSource.TEXT -> scopeLabel(scope)
        else -> request.resultMediaType()?.let { scopeLabel(if (it == MediaType.ANIME) SearchScope.ANIME else SearchScope.MANGA) }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<SearchBrowseViewModel>(key = "search_browse_$key")
        val state by viewModel.state.collectAsState()
        val results by viewModel.results.collectAsState()
        val addToList by viewModel.addToList.collectAsState()
        val request = remember { request() }
        var showFilters by rememberSaveable { mutableStateOf(false) }
        val topBarState = rememberTopAppBarState()
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topBarState)
        val toastManager = rememberToastManager()
        val title = title()
        val resultType = request.resultMediaType()
        val supportsFilters = !(request is SearchRequest.Text && request.scope == SearchScope.CHARACTERS)
        val subtitle = subtitle(request)

        LaunchedEffect(request) { viewModel.start(request) }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .semantics { paneTitle = title },
            topBar = {
                val collapsedFraction = scrollBehavior.state.collapsedFraction
                val collapsedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                Column {
                    CollapsingTopBar(
                        title = title,
                        scrollBehavior = scrollBehavior,
                        navigationIcon = {
                            TopBarIconButton(
                                icon = TablerIcons.Outlined.ArrowLeft,
                                contentDescription = stringResource(Res.string.search_back),
                                onClick = { navigator.pop() },
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        },
                        actions = {
                            if (supportsFilters) {
                                val activeCount = state.filters.activeCount
                                val filtersLabel = if (activeCount > 0) {
                                    stringResource(Res.string.search_filters_active, activeCount)
                                } else {
                                    stringResource(Res.string.search_filters)
                                }
                                TopBarButton(
                                    onClick = { showFilters = true },
                                    position = TopBarButtonPosition.Single,
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    BadgedBox(badge = { if (activeCount > 0) Badge { Text("$activeCount") } }) {
                                        Icon(TablerIcons.Outlined.AdjustmentsHorizontal, contentDescription = filtersLabel)
                                    }
                                }
                            }
                        },
                        containerColor = collapsedContainerColor
                    )
                    subtitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    lerp(
                                        collapsedContainerColor.copy(alpha = 0f),
                                        collapsedContainerColor,
                                        CollapsingTitleMetrics.containerAlpha(collapsedFraction)
                                    )
                                )
                                .padding(
                                    start = CollapsingTopBarDefaults.HorizontalPadding,
                                    end = CollapsingTopBarDefaults.HorizontalPadding,
                                    bottom = 8.dp
                                )
                        )
                    }
                }
            }
        ) { padding ->
            SearchResultsList(
                results = results,
                query = if (source == BrowseSource.TEXT) value else null,
                listStatuses = state.listStatuses,
                onMediaClick = { media -> navigator.push(DetailScreen(media.id, media.mediaType.toDetailMediaType())) },
                onCharacterClick = { character -> navigator.push(CharacterScreen(character.id)) },
                onListClick = viewModel::onAddToListClick,
                onViewAll = {},
                onRetry = viewModel::retry,
                onLoadMore = viewModel::loadMore,
                contentPadding = PaddingValues(bottom = padding.calculateBottomPadding()),
                modifier = Modifier.padding(top = padding.calculateTopPadding())
            )
        }

        if (showFilters) {
            SearchFilterBottomSheet(
                initialFilters = state.filters,
                formatSet = when (resultType) {
                    MediaType.MANGA -> FilterFormatSet.MANGA
                    MediaType.ANIME -> FilterFormatSet.ANIME
                    null -> FilterFormatSet.ALL
                },
                onApply = viewModel::onFiltersApply,
                onDismiss = { showFilters = false }
            )
        }

        AddToListSheetHost(
            state = addToList,
            toastManager = toastManager,
            onDismiss = viewModel::onAddToListDismiss,
            onEventConsumed = viewModel::onAddToListEventConsumed,
            onSave = viewModel::onAddToListSave
        )
    }
}
