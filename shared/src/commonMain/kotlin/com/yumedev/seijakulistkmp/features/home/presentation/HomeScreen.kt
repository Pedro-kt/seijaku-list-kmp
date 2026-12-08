package com.yumedev.seijakulistkmp.features.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.datetime.Clock
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailScreen
import com.yumedev.seijakulistkmp.features.detail.presentation.components.AddToListBottomSheet
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.toCore
import com.yumedev.seijakulistkmp.features.home.domain.model.SectionType
import com.yumedev.seijakulistkmp.features.home.presentation.components.AnimeSection
import com.yumedev.seijakulistkmp.features.home.presentation.components.ContinueReadingSection
import com.yumedev.seijakulistkmp.features.home.presentation.components.ContinueWatchingSection
import com.yumedev.seijakulistkmp.features.home.presentation.components.FeaturedCarousel
import com.yumedev.seijakulistkmp.features.home.presentation.components.FeaturedCarouselSkeleton
import com.yumedev.seijakulistkmp.features.home.presentation.components.HomeLoadingSkeleton
import com.yumedev.seijakulistkmp.features.home.presentation.components.MangaSection
import com.yumedev.seijakulistkmp.features.home.presentation.components.QuickFilterChipsSkeleton
import com.yumedev.seijakulistkmp.features.search.presentation.components.QuickFilterChips
import com.yumedev.seijakulistkmp.features.search.presentation.model.QuickFilter
import com.yumedev.seijakulistkmp.features.home.presentation.model.AnimeCardItem
import com.yumedev.seijakulistkmp.features.home.presentation.model.FeaturedMediaItem
import com.yumedev.seijakulistkmp.features.home.presentation.sectionlist.SectionListScreen
import com.yumedev.seijakulistkmp.features.schedule.presentation.AiringScheduleScreen
import com.yumedev.seijakulistkmp.features.search.presentation.SearchScreen
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertCircle
import dev.seyfarth.tablericons.outlined.Calendar
import dev.seyfarth.tablericons.outlined.Book
import dev.seyfarth.tablericons.outlined.DeviceTv
import dev.seyfarth.tablericons.outlined.Search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoMessage
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.components.AppSnackbarHost

class HomeScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.current ?: return

        val navCallback: (SectionType, MediaType, String) -> Unit = { sectionType, mediaType, title ->
            navigator.push(
                SectionListScreen(
                    sectionType = sectionType,
                    mediaType = mediaType,
                    title = title
                )
            )
        }

        HomeScreenContent(
            onNavigateToAnimeDetail = { animeId ->
                navigator.push(
                    DetailScreen(
                        animeId,
                        MediaType.ANIME
                    )
                )
            },
            onNavigateToMangaDetail = { mangaId ->
                navigator.push(
                    DetailScreen(
                        mangaId,
                        MediaType.MANGA
                    )
                )
            },
            onNavigateToSectionList = navCallback,
            onNavigateToAiringSchedule = {
                navigator.push(AiringScheduleScreen())
            }
        )
    }
}

@Composable
fun HomeScreenContent(
    onNavigateToSearch: () -> Unit = {},
    onNavigateToAnimeDetail: (Int) -> Unit = {},
    onNavigateToMangaDetail: (Int) -> Unit = {},
    onNavigateToSectionList: (SectionType, MediaType, String) -> Unit,
    onNavigateToAiringSchedule: () -> Unit = {}
) {
    val animeViewModel = koinViewModel<AnimeHomeViewModel>()
    val animeState by animeViewModel.state.collectAsState()

    val mangaViewModel = koinViewModel<MangaHomeViewModel>()
    val mangaState by mangaViewModel.state.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val undoLabel = stringResource(Res.string.progress_undo)

    LaunchedEffect(animeState.undoInfo) {
        val info = animeState.undoInfo ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = progressUndoMessage(info),
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            animeViewModel.undoLastChange()
        } else {
            animeViewModel.clearUndo()
        }
    }

    LaunchedEffect(mangaState.undoInfo) {
        val info = mangaState.undoInfo ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = progressUndoMessage(info),
            actionLabel = undoLabel,
            duration = SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            mangaViewModel.undoLastChange()
        } else {
            mangaViewModel.clearUndo()
        }
    }
    val pagerState = rememberPagerState(pageCount = { 2 })
    val animeScrollState = rememberLazyListState()
    val mangaScrollState = rememberLazyListState()

    val isScrolled by remember {
        derivedStateOf {
            val currentScrollState = if (selectedTabIndex == 0) animeScrollState else mangaScrollState
            currentScrollState.firstVisibleItemIndex > 0 || currentScrollState.firstVisibleItemScrollOffset > 100
        }
    }

    LaunchedEffect(selectedTabIndex) {
        pagerState.animateScrollToPage(selectedTabIndex)
    }

    LaunchedEffect(Unit) {
        animeViewModel.loadAllSections()
    }

    LaunchedEffect(selectedTabIndex) {
        if (selectedTabIndex == 1) {
            mangaViewModel.loadAllSections()
        }
    }

    val responsive = ResponsiveTheme.values

    Scaffold(
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        topBar = {
            HomeTopAppBar(
                isScrolled = isScrolled,
                onSearchClick = onNavigateToSearch,
                onCalendarClick = onNavigateToAiringSchedule,
                onNotificationsClick = {
                    // TODO: Navigate to notifications screen
                },
                onProfileClick = {
                    // TODO: Navigate to profile
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                .wrapContentSize(Alignment.Center)
                                .width(120.dp)
                                .height(responsive.smallPadding)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(topStart = responsive.mediumPadding, topEnd = responsive.mediumPadding)
                                )
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.DeviceTv,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(Res.string.nav_anime),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Book,
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(Res.string.nav_manga),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                )
            }

            val showInitialLoading = if (selectedTabIndex == 0) {
                animeState.isInitialLoading
            } else {
                mangaState.isInitialLoading
            }

            if (showInitialLoading) {
                HomeLoadingSkeleton()
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = false
                ) { page ->
                    when (page) {
                        0 -> AnimeTabContent(
                                scrollState = animeScrollState,
                                state = animeState,
                                viewModel = animeViewModel,
                                onRefresh = { animeViewModel.refreshAll() },
                                onFeaturedRetry = { animeViewModel.retryAllAnime() },
                                onFeaturedInteraction = { animeViewModel.onFeaturedAnimeInteraction() },
                                onAiringNowRetry = { animeViewModel.retryAllAnime() },
                                onNextSeasonRetry = { animeViewModel.retryAllAnime() },
                                onTopRatedRetry = { animeViewModel.retryAllAnime() },
                                onAnimeClick = onNavigateToAnimeDetail,
                                onAnimeLongClick = { item -> animeViewModel.onCardLongPress(item.id) },
                                onNavigateToSectionList = onNavigateToSectionList
                            )
                        1 -> MangaTabContent(
                            scrollState = mangaScrollState,
                            state = mangaState,
                            viewModel = mangaViewModel,
                            onRefresh = { mangaViewModel.refreshAll() },
                            onFeaturedRetry = { mangaViewModel.retryAllManga() },
                            onFeaturedInteraction = { mangaViewModel.onFeaturedMangaInteraction() },
                            onPublishingRetry = { mangaViewModel.retryAllManga() },
                            onPopularRetry = { mangaViewModel.retryAllManga() },
                            onTopRatedRetry = { mangaViewModel.retryAllManga() },
                            onRecentlyAddedRetry = { mangaViewModel.retryAllManga() },
                            onManhwaRetry = { mangaViewModel.retryAllManga() },
                            onMangaClick = onNavigateToMangaDetail,
                            onMangaLongClick = { item -> mangaViewModel.onCardLongPress(item.id) },
                            onNavigateToSectionList = onNavigateToSectionList
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeTabContent(
    scrollState: LazyListState,
    state: AnimeHomeState,
    viewModel: AnimeHomeViewModel,
    onRefresh: () -> Unit,
    onFeaturedRetry: () -> Unit,
    onFeaturedInteraction: () -> Unit,
    onAiringNowRetry: () -> Unit,
    onNextSeasonRetry: () -> Unit,
    onTopRatedRetry: () -> Unit,
    onAnimeClick: (Int) -> Unit,
    onAnimeLongClick: (AnimeCardItem) -> Unit,
    onNavigateToSectionList: (SectionType, MediaType, String) -> Unit
) {
    val navigator = LocalNavigator.current
    val responsive = ResponsiveTheme.values
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowEpochSeconds by remember { mutableLongStateOf(Clock.System.now().epochSeconds) }
    val currentTime = remember { { nowEpochSeconds } }

    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onScreenResumed()
            while (true) {
                val nowMillis = Clock.System.now().toEpochMilliseconds()
                nowEpochSeconds = nowMillis / MILLIS_PER_SECOND
                delay(MILLIS_PER_MINUTE - nowMillis % MILLIS_PER_MINUTE)
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        enabled = !state.isLoadingFeaturedAnime && state.featuredAnimeError == null,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(responsive.largeSpacing)
        ) {
        item {
            when {
                state.isLoadingFeaturedAnime -> {
                    FeaturedCarouselSkeleton(modifier = Modifier.padding(top = responsive.horizontalPadding))
                }
                state.featuredAnimeError != null -> {
                    val title = state.featuredAnimeError.title
                    val hint = state.featuredAnimeError.hint

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(400))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = responsive.horizontalPadding, vertical = responsive.horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(responsive.cornerRadius),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(responsive.mediumPadding),
                                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = TablerIcons.Outlined.AlertCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = hint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            FilledTonalButton(
                                onClick = onFeaturedRetry,
                                modifier = Modifier.height(responsive.smallButtonHeight)
                            ) {
                                Text(
                                    text = stringResource(Res.string.retry),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
                state.featuredAnime.isNotEmpty() -> {
                    FeaturedCarousel(
                        items = state.featuredAnime,
                        currentPage = state.currentFeaturedAnimeIndex,
                        modifier = Modifier.padding(top = responsive.horizontalPadding),
                        onItemClick = { item -> onAnimeClick(item.id) },
                        onUserInteraction = onFeaturedInteraction
                    )
                }
            }
        }

        if (state.featuredAnimeError == null) {
            item {
                Spacer(modifier = Modifier.height(responsive.mediumSpacing))
                when {
                    state.isLoadingFeaturedAnime -> {
                        QuickFilterChipsSkeleton()
                    }
                    else -> {
                        QuickFilterChips(
                            onFilterClick = { filter, label ->
                                navigator?.push(
                                    SearchScreen(quickFilter = filter)
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(responsive.mediumSpacing))
            }
        }

        item {
            ContinueWatchingSection(
                list = state.continueWatchingList,
                nextAiringByMediaId = state.nextAiringByMediaId,
                currentTime = currentTime,
                onUpdateProgress = { mediaId, newProgress ->
                    viewModel.updateAnimeProgress(mediaId, newProgress)
                },
                onMediaClick = { mediaId ->
                    onAnimeClick(mediaId)
                }
            )
        }

        item {
            val airingNowTitle = stringResource(Res.string.airing_now)
        AnimeSection(
                title = airingNowTitle,
                items = state.airingNowAnime,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.AIRING_NOW,
                        MediaType.ANIME,
                        airingNowTitle
                    )
                },
                onItemClick = { item -> onAnimeClick(item.id) },
                onItemLongClick = onAnimeLongClick
            )
        }

        item {
            val upcomingTitle = stringResource(Res.string.upcoming_releases)
            AnimeSection(
                title = upcomingTitle,
                items = state.nextSeasonAnime,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.NEXT_SEASON,
                        MediaType.ANIME,
                        upcomingTitle
                    )
                },
                onItemClick = { item -> onAnimeClick(item.id) },
                onItemLongClick = onAnimeLongClick
            )
        }

        item {
            val topRatedTitle = stringResource(Res.string.top_rated)
            AnimeSection(
                title = topRatedTitle,
                items = state.topRatedAnime,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.TOP_RATED_ANIME,
                        MediaType.ANIME,
                        topRatedTitle
                    )
                },
                onItemClick = { item -> onAnimeClick(item.id) },
                onItemLongClick = onAnimeLongClick
            )
        }

        }

        if (state.isBottomSheetVisible && state.selectedMediaDetail != null) {
            val mediaDetail = state.selectedMediaDetail
            val listEntry = state.selectedMediaListEntry

            AddToListBottomSheet(
                mediaTitle = mediaDetail.title,
                mediaType = mediaDetail.type.toCore(),
                mediaStatus = mediaDetail.status,
                totalEpisodes = mediaDetail.episodes,
                totalChapters = null,
                totalVolumes = null,
                currentProgress = listEntry?.progress ?: 0,
                currentProgressVolumes = null,
                currentScore = listEntry?.score,
                currentStatus = listEntry?.status,
                currentNote = listEntry?.notes ?: "",
                currentStartDate = listEntry?.startDate,
                currentRewatches = listEntry?.repeatCount ?: 0,
                currentPriority = listEntry?.priority ?: com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority.MEDIUM,
                latestReleased = viewModel.selectedLatestReleased(),
                onDismiss = { viewModel.dismissBottomSheet() },
                onSave = { status, progress, progressVolumes, score, note, startDate, rewatches, priority ->
                    viewModel.saveToList(status, progress, progressVolumes, score, note, startDate, rewatches, priority)
                }
            )
        }
    }
}

@Composable
private fun MangaTabContent(
    scrollState: LazyListState,
    state: MangaHomeState,
    viewModel: MangaHomeViewModel,
    onRefresh: () -> Unit,
    onFeaturedRetry: () -> Unit,
    onFeaturedInteraction: () -> Unit,
    onPublishingRetry: () -> Unit,
    onPopularRetry: () -> Unit,
    onTopRatedRetry: () -> Unit,
    onRecentlyAddedRetry: () -> Unit,
    onManhwaRetry: () -> Unit,
    onMangaClick: (Int) -> Unit,
    onMangaLongClick: (com.yumedev.seijakulistkmp.features.home.presentation.model.MangaCardItem) -> Unit,
    onNavigateToSectionList: (SectionType, MediaType, String) -> Unit
) {
    val navigator = LocalNavigator.current
    val responsive = ResponsiveTheme.values

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        enabled = !state.isLoadingFeaturedManga && state.featuredMangaError == null,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = scrollState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(responsive.largeSpacing)
        ) {
        item {
            when {
                state.isLoadingFeaturedManga -> {
                    FeaturedCarouselSkeleton(modifier = Modifier.padding(top = responsive.horizontalPadding))
                }
                state.featuredMangaError != null -> {
                    val title = state.featuredMangaError.title
                    val hint = state.featuredMangaError.hint

                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = tween(400))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = responsive.horizontalPadding, vertical = responsive.horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(responsive.cornerRadius),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(responsive.mediumPadding),
                                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = TablerIcons.Outlined.AlertCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = hint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            FilledTonalButton(
                                onClick = onFeaturedRetry,
                                modifier = Modifier.height(responsive.smallButtonHeight)
                            ) {
                                Text(
                                    text = stringResource(Res.string.retry),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
                state.featuredManga.isNotEmpty() -> {
                    FeaturedCarousel(
                        items = state.featuredManga,
                        currentPage = state.currentFeaturedMangaIndex,
                        modifier = Modifier.padding(top = responsive.horizontalPadding),
                        onItemClick = { item -> onMangaClick(item.id) },
                        onUserInteraction = onFeaturedInteraction
                    )
                }
            }
        }

        if (state.featuredMangaError == null) {
            item {
                Spacer(modifier = Modifier.height(responsive.mediumSpacing))
                when {
                    state.isLoadingFeaturedManga -> {
                        QuickFilterChipsSkeleton()
                    }
                    else -> {
                        QuickFilterChips(
                            onFilterClick = { filter, _ ->
                                navigator?.push(
                                    SearchScreen(quickFilter = filter)
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(responsive.mediumSpacing))
            }
        }

        item {
            ContinueReadingSection(
                list = state.continueReadingList,
                onUpdateProgress = { mediaId, newProgress ->
                    viewModel.updateMangaProgress(mediaId, newProgress)
                },
                onMediaClick = { mediaId ->
                    onMangaClick(mediaId)
                }
            )
        }

        item {
            val publishingNowTitle = stringResource(Res.string.publishing_now)
            MangaSection(
                title = publishingNowTitle,
                items = state.publishingManga,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.PUBLISHING_MANGA,
                        MediaType.MANGA,
                        publishingNowTitle
                    )
                },
                onItemClick = { item -> onMangaClick(item.id) },
                onItemLongClick = onMangaLongClick
            )
        }

        // Popular Manga Section
        item {
            val popularMangaTitle = stringResource(Res.string.popular_manga)
            MangaSection(
                title = popularMangaTitle,
                items = state.popularManga,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.POPULAR_MANGA,
                        MediaType.MANGA,
                        popularMangaTitle
                    )
                },
                onItemClick = { item -> onMangaClick(item.id) },
                onItemLongClick = onMangaLongClick
            )
        }

        // Top Rated Section
        item {
            val topRatedMangaTitle = stringResource(Res.string.top_rated_manga)
            MangaSection(
                title = topRatedMangaTitle,
                items = state.topRatedManga,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.TOP_RATED_MANGA,
                        MediaType.MANGA,
                        topRatedMangaTitle
                    )
                },
                onItemClick = { item -> onMangaClick(item.id) },
                onItemLongClick = onMangaLongClick
            )
        }

        // Recently Added Section
        item {
            val recentlyAddedTitle = stringResource(Res.string.recently_added)
            MangaSection(
                title = recentlyAddedTitle,
                items = state.recentlyAddedManga,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.RECENTLY_ADDED,
                        MediaType.MANGA,
                        recentlyAddedTitle
                    )
                },
                onItemClick = { item -> onMangaClick(item.id) },
                onItemLongClick = onMangaLongClick
            )
        }

        // Manhwa & Manhua Section
        item {
            val manhwaTitle = stringResource(Res.string.manhwa)
            MangaSection(
                title = manhwaTitle,
                items = state.manhwaManga,
                onSeeMoreClick = {
                    onNavigateToSectionList(
                        SectionType.MANHWA,
                        MediaType.MANGA,
                        manhwaTitle
                    )
                },
                onItemClick = { item -> onMangaClick(item.id) },
                onItemLongClick = onMangaLongClick
            )
        }

        }

        if (state.isBottomSheetVisible && state.selectedMediaDetail != null) {
            val mediaDetail = state.selectedMediaDetail
            val listEntry = state.selectedMediaListEntry

            AddToListBottomSheet(
                mediaTitle = mediaDetail.title,
                mediaType = mediaDetail.type.toCore(),
                mediaStatus = mediaDetail.status,
                totalEpisodes = null,
                totalChapters = mediaDetail.chapters,
                totalVolumes = mediaDetail.volumes,
                currentProgress = listEntry?.progress ?: 0,
                currentProgressVolumes = listEntry?.progressVolumes,
                currentScore = listEntry?.score,
                currentStatus = listEntry?.status,
                currentNote = listEntry?.notes ?: "",
                currentStartDate = listEntry?.startDate,
                currentRewatches = listEntry?.repeatCount ?: 0,
                currentPriority = listEntry?.priority ?: com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority.MEDIUM,
                onDismiss = { viewModel.dismissBottomSheet() },
                onSave = { status, progress, progressVolumes, score, note, startDate, rewatches, priority ->
                    viewModel.saveToList(status, progress, progressVolumes, score, note, startDate, rewatches, priority)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopAppBar(
    isScrolled: Boolean,
    onSearchClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    TopAppBar(
        title = {
            Image(
                painter = painterResource(
                    if (isDarkTheme) Res.drawable.seijaku_lockup_blanco
                    else Res.drawable.seijaku_lockup_negro
                ),
                contentDescription = stringResource(Res.string.app_name),
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(28.dp)
            )
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = responsive.mediumPadding)
            ) {
                ExpandableSearchChip(
                    isExpanded = isScrolled,
                    onClick = onSearchClick
                )

                Surface(
                    onClick = onCalendarClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.Calendar,
                            contentDescription = "Airing Schedule",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun ExpandableSearchChip(
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values

    val chipWidth by animateDpAsState(
        targetValue = if (isExpanded) 100.dp else 40.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        )
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(responsive.cornerRadius + responsive.smallPadding),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier
            .width(chipWidth)
            .height(40.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = responsive.mediumPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = TablerIcons.Outlined.Search,
                contentDescription = stringResource(Res.string.search),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(),
                exit = shrinkHorizontally() + fadeOut()
            ) {
                Text(
                    text = stringResource(Res.string.search),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = responsive.smallPadding)
                )
            }
        }
    }
}

private const val MILLIS_PER_SECOND = 1_000L
private const val MILLIS_PER_MINUTE = 60_000L
