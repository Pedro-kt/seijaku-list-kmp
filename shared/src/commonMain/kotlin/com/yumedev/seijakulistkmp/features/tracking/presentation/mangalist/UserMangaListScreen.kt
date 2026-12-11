package com.yumedev.seijakulistkmp.features.tracking.presentation.mangalist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.core.domain.model.MediaType as CoreMediaType
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailScreen
import com.yumedev.seijakulistkmp.core.utils.rememberToastManager
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoMessage
import com.yumedev.seijakulistkmp.features.detail.presentation.components.AddToListBottomSheet
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.AnimatedSearchBar
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCardType
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCard
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.SortBottomSheet
import com.yumedev.seijakulistkmp.ui.components.ExpressiveFilterChip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import com.yumedev.seijakulistkmp.ui.components.ExpressiveScrollbar
import com.yumedev.seijakulistkmp.ui.components.topFadingEdge
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.scrollbarLabel
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.rememberMonthNames
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListSortOption
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AdjustmentsHorizontal
import dev.seyfarth.tablericons.outlined.LayoutGrid
import dev.seyfarth.tablericons.outlined.LayoutList
import dev.seyfarth.tablericons.outlined.Search
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.components.AppSnackbarHost

class UserMangaListScreen : Screen {
    @Composable
    override fun Content() {
        val viewModel = koinViewModel<UserMangaListViewModel>()
        val uiState by viewModel.uiState.collectAsState()
        val navigator = LocalNavigator.currentOrThrow

        UserMangaListScreenContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            onNavigateToDetail = { mediaId ->
                navigator.push(DetailScreen(mediaId, MediaType.MANGA))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserMangaListScreenContent(
    uiState: UserMangaListUiState,
    onEvent: (UserMangaListEvent) -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val responsive = ResponsiveTheme.values
    val toastManager = rememberToastManager()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            CollapsingTopBar(
                title = stringResource(Res.string.my_manga_list),
                scrollBehavior = scrollBehavior,
                actions = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(responsive.smallPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = responsive.mediumSpacing)
                    ) {
                        Surface(
                            onClick = { onEvent(UserMangaListEvent.ToggleSearch) },
                            enabled = uiState.entries.isNotEmpty(),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = TablerIcons.Outlined.Search,
                                    contentDescription = stringResource(Res.string.search),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = { onEvent(UserMangaListEvent.ToggleCardType) },
                            enabled = uiState.entries.isNotEmpty(),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = when (uiState.cardType) {
                                        MediaListCardType.Compact -> TablerIcons.Outlined.LayoutGrid
                                        MediaListCardType.Grid -> TablerIcons.Outlined.LayoutList
                                    },
                                    contentDescription = stringResource(Res.string.list_change_view),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = { onEvent(UserMangaListEvent.ShowSortBottomSheet) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = TablerIcons.Outlined.AdjustmentsHorizontal,
                                    contentDescription = stringResource(Res.string.filter_menu),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AnimatedSearchBar(
                visible = uiState.isSearchVisible,
                query = uiState.searchQuery,
                onQueryChange = { onEvent(UserMangaListEvent.Search(it)) },
                onDismiss = { onEvent(UserMangaListEvent.HideSearch) },
                placeholderRes = Res.string.search_manga_placeholder
            )

            StatusFilterChips(
                stats = uiState.stats,
                selectedStatus = uiState.selectedStatus,
                onStatusSelected = { status ->
                    onEvent(UserMangaListEvent.FilterByStatus(status))
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (uiState.isSearchVisible) {
                            focusManager.clearFocus()
                        }
                    }
            ) {
                when {
                    uiState.isLoading && uiState.entries.isEmpty() -> {
                        LoadingState()
                    }
                    uiState.error != null -> {
                        ErrorState(
                            error = uiState.error,
                            onRetry = { onEvent(UserMangaListEvent.Refresh) }
                        )
                    }
                    uiState.filteredEntries.isEmpty() -> {
                        EmptyState(
                            selectedStatus = uiState.selectedStatus
                        )
                    }
                    else -> {
                        MangaListContent(
                            entries = uiState.filteredEntries,
                            cardType = uiState.cardType,
                            sortOption = uiState.sortBy,
                            onEvent = onEvent,
                            onNavigateToDetail = onNavigateToDetail
                        )
                    }
                }
            }
        }
    }

    val deleteSuccessMessage = stringResource(Res.string.list_deleted_success)
    val statusUpdatedMessage = stringResource(Res.string.list_status_updated)
    val listUpdatedMessage = stringResource(Res.string.list_updated_success)
    val validationProgressZeroPlanning = stringResource(Res.string.detail_validation_progress_zero_planning)
    val validationProgressComplete = stringResource(Res.string.detail_validation_progress_complete)
    val validationProgressNegative = stringResource(Res.string.detail_validation_progress_negative)
    val validationProgressExceedsMax = stringResource(Res.string.detail_validation_progress_exceeds_max)
    val validationProgressExceedsTotal = stringResource(Res.string.detail_validation_progress_exceeds_total)
    val undoLabel = stringResource(Res.string.progress_undo)

    LaunchedEffect(uiState.undoInfo) {
        val info = uiState.undoInfo ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = progressUndoMessage(info),
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            onEvent(UserMangaListEvent.UndoLastChange)
        } else {
            onEvent(UserMangaListEvent.ClearUndo)
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { messageKey ->
            val message = when (messageKey) {
                "list_deleted_success" -> deleteSuccessMessage
                "list_status_updated" -> statusUpdatedMessage
                "list_updated_success" -> listUpdatedMessage
                "detail_validation_progress_zero_planning" -> validationProgressZeroPlanning
                "detail_validation_progress_complete" -> validationProgressComplete
                "detail_validation_progress_negative" -> validationProgressNegative
                "detail_validation_progress_exceeds_total" -> validationProgressExceedsTotal
                else -> if (messageKey.startsWith("detail_validation_progress_exceeds_max|")) {
                    validationProgressExceedsMax.replace("%1\$d", messageKey.substringAfter("|"))
                } else {
                    messageKey
                }
            }
            toastManager.showToast(message)
            onEvent(UserMangaListEvent.ClearSuccessMessage)
        }
    }

    if (uiState.isSortBottomSheetVisible) {
        SortBottomSheet(
            selectedSortOption = uiState.sortBy,
            ascending = uiState.ascending,
            onSortOptionSelected = { sortOption, ascending ->
                onEvent(UserMangaListEvent.SortBy(sortOption, ascending))
            },
            onDismiss = { onEvent(UserMangaListEvent.HideSortBottomSheet) }
        )
    }

    uiState.editingEntry?.let { entry ->
        if (uiState.isEditBottomSheetVisible) {
            AddToListBottomSheet(
                mediaTitle = entry.mediaInfo?.title ?: "",
                mediaType = CoreMediaType.MANGA,
                mediaStatus = entry.mediaInfo?.mediaStatus ?: entry.mediaStatus,
                totalEpisodes = null,
                totalChapters = entry.mediaInfo?.totalChapters,
                totalVolumes = entry.mediaInfo?.totalVolumes,
                currentProgress = entry.progress,
                currentProgressVolumes = entry.progressVolumes,
                currentScore = entry.score,
                currentStatus = entry.status,
                currentNote = entry.notes ?: "",
                currentStartDate = entry.startDate,
                currentRewatches = entry.repeatCount,
                currentPriority = entry.priority,
                onDismiss = { onEvent(UserMangaListEvent.HideEditBottomSheet) },
                onSave = { status, progress, progressVolumes, score, note, startDate, rewatches, priority ->
                    onEvent(
                        UserMangaListEvent.SaveEditedEntry(
                            status = status,
                            progress = progress,
                            progressVolumes = progressVolumes,
                            score = score,
                            note = note,
                            startDate = startDate,
                            rewatches = rewatches,
                            priority = priority
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun StatusFilterChips(
    stats: com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStats?,
    selectedStatus: MediaListStatus?,
    onStatusSelected: (MediaListStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    LazyRow(
        modifier = modifier
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = responsive.horizontalPadding, vertical = responsive.mediumSpacing),
        horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
    ) {
        item {
            ExpressiveFilterChip(
                selected = selectedStatus == null,
                onClick = { onStatusSelected(null) },
                label = {
                    Text(
                        text = if (stats != null) {
                            "${stringResource(Res.string.all)} • ${stats.totalEntries}"
                        } else {
                            stringResource(Res.string.all)
                        }
                    )
                }
            )
        }

        val statusItems = listOf(
            MediaListStatus.CURRENT to Res.string.list_status_reading_short,
            MediaListStatus.COMPLETED to Res.string.list_status_completed,
            MediaListStatus.PLANNING to Res.string.list_status_plan_to_read_short,
            MediaListStatus.PAUSED to Res.string.list_status_paused,
            MediaListStatus.DROPPED to Res.string.list_status_dropped,
            MediaListStatus.REPEATING to Res.string.list_status_rereading
        )

        items(
            items = statusItems,
            key = { it.first }
        ) { (status, labelRes) ->
            val count = stats?.let {
                when (status) {
                    MediaListStatus.CURRENT -> it.currentCount
                    MediaListStatus.COMPLETED -> it.completedCount
                    MediaListStatus.PLANNING -> it.planningCount
                    MediaListStatus.PAUSED -> it.pausedCount
                    MediaListStatus.DROPPED -> it.droppedCount
                    MediaListStatus.REPEATING -> it.repeatingCount
                }
            }

            ExpressiveFilterChip(
                selected = selectedStatus == status,
                onClick = { onStatusSelected(status) },
                label = {
                    Text(
                        text = if (count != null && count > 0) {
                            "${stringResource(labelRes)} • $count"
                        } else {
                            stringResource(labelRes)
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(
    error: String,
    onRetry: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
        ) {
            Text(
                text = stringResource(Res.string.error),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = responsive.xlargePadding)
            )
            Button(onClick = onRetry) {
                Text(stringResource(Res.string.retry))
            }
        }
    }
}

@Composable
private fun EmptyState(
    selectedStatus: MediaListStatus?
) {
    val responsive = ResponsiveTheme.values
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
        ) {
            Text(
                text = if (selectedStatus != null) {
                    stringResource(Res.string.no_items_in_category)
                } else {
                    stringResource(Res.string.empty_manga_list)
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            if (selectedStatus == null) {
                Text(
                    text = stringResource(Res.string.empty_list_hint_manga),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = responsive.xlargePadding)
                )
            }
        }
    }
}

@Composable
private fun MangaListContent(
    entries: List<MediaListEntry>,
    cardType: MediaListCardType,
    sortOption: MediaListSortOption,
    onEvent: (UserMangaListEvent) -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val responsive = ResponsiveTheme.values
    val monthNames = rememberMonthNames()
    when (cardType) {
        MediaListCardType.Compact -> {
            val listState = rememberLazyListState()
            val edgeFade by animateFloatAsState(
                targetValue = if (listState.canScrollBackward) 1f else 0f,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()
            )
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .topFadingEdge { edgeFade },
                    contentPadding = PaddingValues(top = responsive.largePadding, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        MediaListCard(
                            entry = entry,
                            cardType = cardType,
                            onIncrementProgress = {
                                onEvent(UserMangaListEvent.IncrementProgress(entry.mediaId))
                            },
                            onEditClick = {
                                onEvent(UserMangaListEvent.EditEntry(entry))
                            },
                            onStatusChange = { newStatus ->
                                onEvent(UserMangaListEvent.ChangeStatus(entry.mediaId, newStatus))
                            },
                            onDeleteClick = {
                                onEvent(UserMangaListEvent.RemoveEntry(entry.mediaId))
                            },
                            onClick = {
                                onNavigateToDetail(entry.mediaId)
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = responsive.horizontalPadding)
                        )
                    }
                }
                ExpressiveScrollbar(
                    state = listState,
                    labelFor = { index ->
                        entries.getOrNull(index)?.let { scrollbarLabel(it, sortOption, monthNames) }
                    }
                )
            }
        }
        MediaListCardType.Grid -> {
            val gridState = rememberLazyGridState()
            val edgeFade by animateFloatAsState(
                targetValue = if (gridState.canScrollBackward) 1f else 0f,
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()
            )
            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxSize()
                        .topFadingEdge { edgeFade },
                    contentPadding = PaddingValues(start = responsive.horizontalPadding, end = responsive.horizontalPadding, top = responsive.largePadding, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        MediaListCard(
                            entry = entry,
                            cardType = cardType,
                            onIncrementProgress = {
                                onEvent(UserMangaListEvent.IncrementProgress(entry.mediaId))
                            },
                            onEditClick = {
                                onEvent(UserMangaListEvent.EditEntry(entry))
                            },
                            onStatusChange = { newStatus ->
                                onEvent(UserMangaListEvent.ChangeStatus(entry.mediaId, newStatus))
                            },
                            onDeleteClick = {
                                onEvent(UserMangaListEvent.RemoveEntry(entry.mediaId))
                            },
                            onClick = {
                                onNavigateToDetail(entry.mediaId)
                            }
                        )
                    }
                }
                ExpressiveScrollbar(
                    state = gridState,
                    labelFor = { index ->
                        entries.getOrNull(index)?.let { scrollbarLabel(it, sortOption, monthNames) }
                    }
                )
            }
        }
    }
}
