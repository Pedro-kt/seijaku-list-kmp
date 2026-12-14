package com.yumedev.seijakulistkmp.features.home.presentation.sectionlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailScreen
import com.yumedev.seijakulistkmp.features.home.domain.model.SectionType
import com.yumedev.seijakulistkmp.features.home.presentation.components.AnimeCard
import com.yumedev.seijakulistkmp.features.home.presentation.model.AnimeCardItem
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertCircle
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar

data class SectionListScreen(
    val sectionType: SectionType,
    val mediaType: MediaType,
    val title: String
) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current ?: return

        val viewModel = koinViewModel<SectionListViewModel> {
            parametersOf(sectionType, mediaType)
        }
        val state by viewModel.state.collectAsState()

        SectionListScreenContent(
            title = title,
            state = state,
            onBackClick = { navigator.pop() },
            onItemClick = { item ->
                navigator.push(DetailScreen(item.id, mediaType))
            },
            onLoadMore = { viewModel.loadNextPage() },
            onRetry = { viewModel.retry() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionListScreenContent(
    title: String,
    state: SectionListState,
    onBackClick: () -> Unit,
    onItemClick: (AnimeCardItem) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val listState = rememberLazyGridState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex != null && lastVisibleIndex >= state.items.size - 6) {
                    onLoadMore()
                }
            }
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CollapsingTopBar(
                title = title,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    TopBarIconButton(
                        icon = TablerIcons.Outlined.ArrowLeft,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.error != null && state.items.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(responsive.xlargePadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.AlertCircle,
                            contentDescription = null,
                            modifier = Modifier.size(responsive.largeIconSize),
                            tint = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(responsive.largePadding))

                        Text(
                            text = state.error,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(responsive.largePadding))

                        Button(onClick = onRetry) {
                            Text("Retry")
                        }
                    }
                }

                state.items.isNotEmpty() -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        state = listState,
                        contentPadding = PaddingValues(responsive.horizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
                        verticalArrangement = Arrangement.spacedBy(responsive.largePadding),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.items) { item ->
                            AnimeCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                useAspectRatio = true
                            )
                        }

                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(responsive.horizontalPadding),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(responsive.smallIconSize)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    Text(
                        text = "No items found",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}
