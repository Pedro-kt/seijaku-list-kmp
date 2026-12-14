package com.yumedev.seijakulistkmp.features.achievements.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementCard
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementDetailSheet
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementsLoadingSkeleton
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementsSectionHeader
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.CategoryFilterChips
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.LevelIndicator
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.ACHIEVEMENTS_INTRO_DURATION_MS
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.CategoryProgress
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.entrance
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.staggerDelay
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertCircle
import dev.seyfarth.tablericons.outlined.ArrowLeft
import dev.seyfarth.tablericons.outlined.Trophy
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_back
import seijakulistkmp.shared.generated.resources.achievements_empty_category
import seijakulistkmp.shared.generated.resources.achievements_empty_message
import seijakulistkmp.shared.generated.resources.achievements_error_message
import seijakulistkmp.shared.generated.resources.achievements_retry
import seijakulistkmp.shared.generated.resources.achievements_show_all
import seijakulistkmp.shared.generated.resources.achievements_title

private enum class ContentKind { LOADING, ERROR, EMPTY, READY }

private class LastReadyState {
    var value: AchievementsState? = null
}

private val MAX_CONTENT_WIDTH: Dp = 1040.dp
private val MIN_CELL_WIDTH: Dp = 320.dp
private const val MAX_CELL_FONT_SCALE = 1.5f

class AchievementsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<AchievementsViewModel>()
        val state by viewModel.state.collectAsState()
        var selectedAchievementId by rememberSaveable { mutableStateOf<String?>(null) }
        var introPlayed by rememberSaveable { mutableStateOf(false) }
        val motion = MaterialTheme.motionScheme
        val layoutDirection = LocalLayoutDirection.current
        val lastReady = remember { LastReadyState() }
        if (state.content is AchievementsContent.Ready) lastReady.value = state

        LaunchedEffect(state.isEnabled) {
            if (!state.isEnabled) navigator.pop()
        }

        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                CollapsingTopBar(
                    title = stringResource(Res.string.achievements_title),
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        TopBarIconButton(
                            icon = TablerIcons.Outlined.ArrowLeft,
                            contentDescription = stringResource(Res.string.achievements_back),
                            onClick = { navigator.pop() },
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    expandedTitleStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    collapsedTitleStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        ) { paddingValues ->
            val kind = when (state.content) {
                AchievementsContent.Loading -> ContentKind.LOADING
                AchievementsContent.Error -> ContentKind.ERROR
                AchievementsContent.Empty -> ContentKind.EMPTY
                is AchievementsContent.Ready -> ContentKind.READY
            }

            AnimatedContent(
                targetState = kind,
                transitionSpec = {
                    fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = paddingValues.calculateStartPadding(layoutDirection),
                        top = paddingValues.calculateTopPadding(),
                        end = paddingValues.calculateEndPadding(layoutDirection)
                    ),
                label = "achievementsContent"
            ) { target ->
                when (target) {
                    ContentKind.LOADING -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AchievementsLoadingSkeleton(
                            horizontalPadding = maxOf(16.dp, ResponsiveTheme.values.horizontalPadding),
                            modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH)
                        )
                    }

                    ContentKind.ERROR -> MessageWithRetry(
                        icon = TablerIcons.Outlined.AlertCircle,
                        message = Res.string.achievements_error_message,
                        isError = true,
                        onRetry = viewModel::retry
                    )

                    ContentKind.EMPTY -> MessageWithRetry(
                        icon = TablerIcons.Outlined.Trophy,
                        message = Res.string.achievements_empty_message,
                        isError = false,
                        onRetry = viewModel::retry
                    )

                    ContentKind.READY -> AchievementsGrid(
                        state = lastReady.value ?: state,
                        playIntro = !introPlayed,
                        onIntroFinished = { introPlayed = true },
                        bottomPadding = paddingValues.calculateBottomPadding(),
                        onCategorySelected = viewModel::selectCategory,
                        onAchievementClick = { selectedAchievementId = it }
                    )
                }
            }
        }

        val selectedAchievement = selectedAchievementId?.let { id ->
            state.achievements.firstOrNull { it.achievement.id == id }
        }
        selectedAchievement?.let { achievement ->
            AchievementDetailSheet(
                userAchievement = achievement,
                onDismiss = { selectedAchievementId = null }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AchievementsGrid(
    state: AchievementsState,
    playIntro: Boolean,
    onIntroFinished: () -> Unit,
    bottomPadding: Dp,
    onCategorySelected: (String?) -> Unit,
    onAchievementClick: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val horizontalPadding = maxOf(16.dp, ResponsiveTheme.values.horizontalPadding)
    val fontScale = LocalDensity.current.fontScale
    val minCellWidth = MIN_CELL_WIDTH * fontScale.coerceIn(1f, MAX_CELL_FONT_SCALE)
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val filtersIndex = if (state.userLevel != null) 1 else 0

    LaunchedEffect(Unit) {
        if (playIntro) {
            delay(ACHIEVEMENTS_INTRO_DURATION_MS)
            onIntroFinished()
        }
    }

    val selectCategory: (String?) -> Unit = { categoryId ->
        onCategorySelected(categoryId)
        scope.launch { gridState.revealFilters(filtersIndex, animate = !reduceMotion) }
    }

    val motion = MaterialTheme.motionScheme
    val fadeInSpec = if (reduceMotion) null else motion.defaultEffectsSpec<Float>()
    val fadeOutSpec = if (reduceMotion) null else motion.fastEffectsSpec<Float>()
    val placementSpec = if (reduceMotion) null else motion.defaultSpatialSpec<IntOffset>()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minCellWidth),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = MAX_CONTENT_WIDTH),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 8.dp,
                bottom = bottomPadding + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.userLevel?.let { userLevel ->
                item(key = "level", span = { GridItemSpan(maxLineSpan) }, contentType = "level") {
                    LevelIndicator(
                        userLevel = userLevel,
                        unlockedCount = state.unlockedCount,
                        totalCount = state.totalCount,
                        completionPercent = state.completionPercent,
                        showWelcome = !state.hasAnyProgress,
                        playIntro = playIntro
                    )
                }
            }

            stickyHeader(key = "filters", contentType = "filters") {
                CategoryFilterChips(
                    categories = state.categories,
                    progressByCategory = state.progressByCategory,
                    totalProgress = CategoryProgress(state.unlockedCount, state.totalCount),
                    selectedCategoryId = state.selectedCategoryId,
                    onCategorySelected = selectCategory,
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    modifier = Modifier
                        .bleedHorizontally(horizontalPadding)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(vertical = 8.dp)
                )
            }

            if (state.filteredAchievements.isEmpty()) {
                item(key = "empty_category", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") {
                    EmptyCategory(onShowAll = { selectCategory(null) })
                }
            }

            var staggerBase = 0
            state.sections.forEach { section ->
                val base = staggerBase
                staggerBase += section.items.size + 1

                item(
                    key = "section_${section.type.name}",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "section"
                ) {
                    AchievementsSectionHeader(
                        type = section.type,
                        count = section.items.size,
                        modifier = Modifier
                            .animateItem(fadeInSpec = fadeInSpec, placementSpec = placementSpec, fadeOutSpec = fadeOutSpec)
                            .entrance(play = playIntro, delayMillis = staggerDelay(base))
                    )
                }

                itemsIndexed(
                    items = section.items,
                    key = { _, item -> item.achievement.id },
                    contentType = { _, _ -> "achievement" }
                ) { index, userAchievement ->
                    AchievementCard(
                        userAchievement = userAchievement,
                        onClick = { onAchievementClick(userAchievement.achievement.id) },
                        modifier = Modifier
                            .animateItem(fadeInSpec = fadeInSpec, placementSpec = placementSpec, fadeOutSpec = fadeOutSpec)
                            .entrance(play = playIntro, delayMillis = staggerDelay(base + index + 1))
                    )
                }
            }
        }
    }
}

private suspend fun LazyGridState.revealFilters(filtersIndex: Int, animate: Boolean) {
    if (firstVisibleItemIndex <= filtersIndex) return
    if (animate) animateScrollToItem(filtersIndex) else scrollToItem(filtersIndex)
}

private fun Modifier.bleedHorizontally(amount: Dp): Modifier = layout { measurable, constraints ->
    val extra = amount.roundToPx() * 2
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) {
        placeable.place(-extra / 2, 0)
    }
}

@Composable
private fun EmptyCategory(onShowAll: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(Res.string.achievements_empty_category),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = onShowAll) {
            Text(stringResource(Res.string.achievements_show_all))
        }
    }
}

@Composable
private fun MessageWithRetry(
    icon: ImageVector,
    message: StringResource,
    isError: Boolean,
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            FilledTonalButton(onClick = onRetry) {
                Text(stringResource(Res.string.achievements_retry))
            }
        }
    }
}
