package com.yumedev.seijakulistkmp.features.main.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.features.anime.presentation.list.AnimeListScreenContent
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailScreen
import com.yumedev.seijakulistkmp.features.home.presentation.HomeScreenContent
import com.yumedev.seijakulistkmp.features.manga.presentation.MangaListScreenContent
import com.yumedev.seijakulistkmp.features.profile.presentation.ProfileScreen
import com.yumedev.seijakulistkmp.features.schedule.presentation.AiringScheduleScreen
import com.yumedev.seijakulistkmp.features.settings.presentation.SettingsScreen
import com.yumedev.seijakulistkmp.features.search.presentation.SearchScreenContent
import com.yumedev.seijakulistkmp.features.welcome.presentation.WelcomeScreen
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.home.presentation.sectionlist.SectionListScreen


class MainScreen : Screen {
    @Composable
    override fun Content() {
        MainScreenContent()
    }
}

private val BottomNavItemSaver = Saver<BottomNavItem, Int>(
    save = { it.index },
    restore = { BottomNavItem.fromIndex(it) }
)

private val NavigationStackSaver = listSaver<SnapshotStateList<BottomNavItem>, Int>(
    save = { stack -> stack.map { it.index } },
    restore = { indexes -> indexes.map { BottomNavItem.fromIndex(it) }.toMutableStateList() }
)

@Composable
fun MainScreenContent() {
    val navigator = LocalNavigator.currentOrThrow
    var selectedItem by rememberSaveable(stateSaver = BottomNavItemSaver) {
        mutableStateOf<BottomNavItem>(BottomNavItem.Home)
    }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var shouldExpandSearch by remember { mutableStateOf(false) }
    val navigationStack = rememberSaveable(saver = NavigationStackSaver) {
        mutableStateListOf<BottomNavItem>(BottomNavItem.Home)
    }
    var hasBarEntered by rememberSaveable { mutableStateOf(false) }

    val navigateToItem: (BottomNavItem) -> Unit = { newItem ->
        if (navigationStack.lastOrNull() != newItem) {
            navigationStack.add(newItem)
        }
        selectedItem = newItem
    }

    LaunchedEffect(Unit) {
        hasBarEntered = true
    }

    BackHandler(enabled = navigationStack.size > 1) {
        navigationStack.removeAt(navigationStack.lastIndex)
        selectedItem = navigationStack.last()
    }

    LaunchedEffect(selectedItem) {
        if (selectedItem != BottomNavItem.Search) {
            isSearchExpanded = false
            shouldExpandSearch = false
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            AnimatedVisibility(
                visible = hasBarEntered && !isSearchExpanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    expandFrom = Alignment.Top
                ) + fadeIn(animationSpec = tween(durationMillis = 300)),
                exit = shrinkVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    shrinkTowards = Alignment.Top
                ) + fadeOut(animationSpec = tween(durationMillis = 200))
            ) {
                SlidingNavigationBar(
                    selectedItem = selectedItem,
                    onItemSelected = navigateToItem
                )
            }
        }
    ) { paddingValues ->
        val bottomBarPadding = PaddingValues(bottom = paddingValues.calculateBottomPadding())

        AnimatedContent(
            targetState = selectedItem,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottomBarPadding)
                .consumeWindowInsets(bottomBarPadding),
            transitionSpec = {
                val isForward = targetState.index > initialState.index
                val slideDirection = if (isForward) 1 else -1
                val enterOffset = slideDirection * 1000
                val exitOffset = -slideDirection * 1000

                (slideInHorizontally(
                    initialOffsetX = { enterOffset },
                    animationSpec = tween(durationMillis = 300)
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 300)
                )) togetherWith (slideOutHorizontally(
                    targetOffsetX = { exitOffset },
                    animationSpec = tween(durationMillis = 300)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 300)
                ))
            },
            label = "BottomNavTransition"
        ) { targetItem ->
            when (targetItem) {
                BottomNavItem.Home -> HomeScreenContent(
                    onNavigateToSearch = {
                        shouldExpandSearch = true
                        navigateToItem(BottomNavItem.Search)
                    },
                    onNavigateToAnimeDetail = { animeId ->
                        navigator.push(DetailScreen(animeId, MediaType.ANIME))
                    },
                    onNavigateToMangaDetail = { mangaId ->
                        navigator.push(DetailScreen(mangaId, MediaType.MANGA))
                    },
                    onNavigateToSectionList = { sectionType, mediaType, title ->
                        navigator.push(SectionListScreen(sectionType, mediaType, title))
                    },
                    onNavigateToAiringSchedule = {
                        navigator.push(AiringScheduleScreen())
                    }
                )
                BottomNavItem.Anime -> AnimeListScreenContent()
                BottomNavItem.Manga -> MangaListScreenContent()
                BottomNavItem.Search -> SearchScreenContent(
                    shouldExpandOnStart = shouldExpandSearch,
                    onExpandedChange = { isExpanded ->
                        isSearchExpanded = isExpanded
                    },
                    onExpandHandled = {
                        shouldExpandSearch = false
                    },
                    onNavigateToAnimeDetail = { animeId ->
                        navigator.push(DetailScreen(animeId, MediaType.ANIME))
                    },
                    onNavigateToMangaDetail = { mangaId ->
                        navigator.push(DetailScreen(mangaId, MediaType.MANGA))
                    }
                )
                BottomNavItem.Profile -> ProfileScreen().Content()
            }
        }
    }
}
