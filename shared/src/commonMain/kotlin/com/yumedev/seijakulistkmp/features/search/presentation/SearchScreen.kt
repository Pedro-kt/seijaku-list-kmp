package com.yumedev.seijakulistkmp.features.search.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import cafe.adriel.voyager.navigator.LocalNavigator
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.utils.rememberToastManager
import com.yumedev.seijakulistkmp.features.character.presentation.CharacterScreen
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.presentation.browse.SearchBrowseScreen
import com.yumedev.seijakulistkmp.features.search.presentation.components.AddToListSheetHost
import com.yumedev.seijakulistkmp.features.search.presentation.components.CollapsedSearchContent
import com.yumedev.seijakulistkmp.features.search.presentation.components.ExpandedSearchContent
import com.yumedev.seijakulistkmp.features.search.presentation.components.FilterFormatSet
import com.yumedev.seijakulistkmp.features.search.presentation.components.SearchFilterBottomSheet
import com.yumedev.seijakulistkmp.ui.components.ANIME_TAB_INDEX
import com.yumedev.seijakulistkmp.ui.components.MANGA_TAB_INDEX
import com.yumedev.seijakulistkmp.ui.components.MediaTypeTabRow
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import dev.seyfarth.tablericons.outlined.Search
import dev.seyfarth.tablericons.outlined.X
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.clear_search
import seijakulistkmp.shared.generated.resources.search
import seijakulistkmp.shared.generated.resources.search_back
import seijakulistkmp.shared.generated.resources.search_placeholder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    shouldExpandOnStart: Boolean = false,
    onExpandedChange: (Boolean) -> Unit = {},
    onExpandHandled: () -> Unit = {},
    onNavigateToAnimeDetail: (Int) -> Unit = {},
    onNavigateToMangaDetail: (Int) -> Unit = {}
) {
    val viewModel = koinViewModel<SearchViewModel>()
    val state by viewModel.state.collectAsState()
    val results by viewModel.results.collectAsState()
    val addToList by viewModel.addToList.collectAsState()
    val navigator = LocalNavigator.current
    val toastManager = rememberToastManager()
    val coroutineScope = rememberCoroutineScope()
    val responsive = ResponsiveTheme.values

    val searchBarState = rememberSearchBarState(
        initialValue = if (state.isExpanded) SearchBarValue.Expanded else SearchBarValue.Collapsed
    )
    val textFieldState = rememberTextFieldState(initialText = state.query)
    var showFilters by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(shouldExpandOnStart) {
        if (shouldExpandOnStart) {
            viewModel.onExpandedChange(true)
            onExpandHandled()
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { viewModel.onQueryChange(it) }
    }
    LaunchedEffect(state.query) {
        if (textFieldState.text.toString() != state.query) {
            textFieldState.setTextAndPlaceCursorAtEnd(state.query)
        }
    }
    LaunchedEffect(searchBarState) {
        snapshotFlow { searchBarState.currentValue }
            .drop(1)
            .collect { viewModel.onExpandedChange(it == SearchBarValue.Expanded) }
    }
    LaunchedEffect(state.isExpanded) {
        val expanded = searchBarState.currentValue == SearchBarValue.Expanded
        if (state.isExpanded && !expanded) {
            searchBarState.animateToExpanded()
        } else if (!state.isExpanded && expanded) {
            searchBarState.animateToCollapsed()
        }
        onExpandedChange(state.isExpanded)
    }

    fun openMedia(id: Int, mediaType: MediaType) {
        viewModel.onResultOpened()
        when (mediaType) {
            MediaType.ANIME -> onNavigateToAnimeDetail(id)
            MediaType.MANGA -> onNavigateToMangaDetail(id)
        }
    }

    val placeholder = stringResource(Res.string.search_placeholder)
    val searchLabel = stringResource(Res.string.search)
    val backLabel = stringResource(Res.string.search_back)
    val clearLabel = stringResource(Res.string.clear_search)

    val inputField = @Composable {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = searchBarState,
            onSearch = { viewModel.onSearchSubmit() },
            placeholder = { Text(placeholder) },
            leadingIcon = {
                if (searchBarState.currentValue == SearchBarValue.Expanded) {
                    IconButton(onClick = { coroutineScope.launch { searchBarState.animateToCollapsed() } }) {
                        Icon(TablerIcons.Outlined.ArrowLeft, contentDescription = backLabel)
                    }
                } else {
                    Icon(TablerIcons.Outlined.Search, contentDescription = null)
                }
            },
            trailingIcon = {
                if (textFieldState.text.isNotEmpty()) {
                    IconButton(onClick = { textFieldState.setTextAndPlaceCursorAtEnd("") }) {
                        Icon(TablerIcons.Outlined.X, contentDescription = clearLabel)
                    }
                }
            },
            modifier = Modifier.semantics { contentDescription = searchLabel }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            SearchBar(
                state = searchBarState,
                inputField = inputField,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = responsive.horizontalPadding)
            )
            MediaTypeTabRow(
                selectedIndex = if (state.browseMediaType == MediaType.MANGA) MANGA_TAB_INDEX else ANIME_TAB_INDEX,
                onSelect = { index ->
                    viewModel.onBrowseMediaTypeChange(if (index == MANGA_TAB_INDEX) MediaType.MANGA else MediaType.ANIME)
                },
                modifier = Modifier.padding(top = responsive.smallSpacing)
            )
            CollapsedSearchContent(
                state = state,
                onQuickFilterClick = { navigator?.push(SearchBrowseScreen.quick(it, state.browseMediaType)) },
                onTrendingClick = { openMedia(it.id, it.mediaType) },
                onRetryTrending = viewModel::retryTrending,
                onRecentSearchClick = viewModel::onRecentSearchClick,
                onRemoveRecentSearch = viewModel::onRemoveRecentSearch,
                onClearRecentSearches = viewModel::onClearRecentSearches,
                onMoodClick = { navigator?.push(SearchBrowseScreen.mood(it, state.browseMediaType)) },
                onGenreClick = { navigator?.push(SearchBrowseScreen.genre(it, state.browseMediaType)) }
            )
        }
    }

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = inputField
    ) {
        ExpandedSearchContent(
            state = state,
            results = results,
            onScopeChange = viewModel::onScopeChange,
            onFiltersClick = { showFilters = true },
            onRecentSearchClick = viewModel::onRecentSearchClick,
            onRemoveRecentSearch = viewModel::onRemoveRecentSearch,
            onClearRecentSearches = viewModel::onClearRecentSearches,
            onMediaClick = { openMedia(it.id, it.mediaType) },
            onCharacterClick = {
                viewModel.onResultOpened()
                navigator?.push(CharacterScreen(it.id))
            },
            onListClick = viewModel::onAddToListClick,
            onViewAll = { scope ->
                viewModel.onResultOpened()
                navigator?.push(SearchBrowseScreen.text(state.query.trim(), scope, state.filters))
            },
            onRetry = viewModel::retry,
            onLoadMore = viewModel::loadMore
        )

        if (showFilters) {
            SearchFilterBottomSheet(
                initialFilters = state.filters,
                formatSet = when (state.scope) {
                    SearchScope.ANIME -> FilterFormatSet.ANIME
                    SearchScope.MANGA -> FilterFormatSet.MANGA
                    else -> FilterFormatSet.ALL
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
