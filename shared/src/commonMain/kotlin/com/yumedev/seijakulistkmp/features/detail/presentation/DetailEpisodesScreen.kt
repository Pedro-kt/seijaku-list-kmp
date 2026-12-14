package com.yumedev.seijakulistkmp.features.detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.core.utils.rememberUrlOpener
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.components.DetailContentMaxWidth
import com.yumedev.seijakulistkmp.features.detail.presentation.components.EpisodeRow
import com.yumedev.seijakulistkmp.features.detail.presentation.model.EpisodeUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.EpisodeFavorites
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_episodes
import seijakulistkmp.shared.generated.resources.search_back

data class DetailEpisodesScreen(
    val mediaId: Int,
    val mediaType: MediaType
) : Screen {

    override val key: ScreenKey = uniqueScreenKey

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<DetailViewModel>(key = detailViewModelKey(mediaId, mediaType))
        val state by viewModel.state.collectAsState()
        val urlOpener = rememberUrlOpener()
        val responsive = ResponsiveTheme.values
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        LaunchedEffect(mediaId, mediaType) {
            viewModel.loadMediaDetail(mediaId, mediaType)
        }

        val episodes = remember(state.mediaDetail?.episodeList) {
            state.mediaDetail?.episodeList.orEmpty().mapIndexed { index, episode ->
                EpisodeUiModel(
                    key = EpisodeFavorites.key(episode.number, index),
                    displayNumber = episode.number,
                    title = episode.title?.takeIf { it.isNotBlank() },
                    thumbnail = episode.thumbnail,
                    url = episode.url,
                    site = episode.site,
                    isFavorite = episode.isFavorite
                )
            }
        }

        Scaffold(
            topBar = {
                CollapsingTopBar(
                    title = state.mediaDetail?.title ?: stringResource(Res.string.detail_episodes),
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        TopBarIconButton(
                            icon = TablerIcons.Outlined.ArrowLeft,
                            contentDescription = stringResource(Res.string.search_back),
                            onClick = { navigator.pop() },
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                )
            },
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        ) { padding ->
            if (state.mediaDetail == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator()
                }
                return@Scaffold
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .wrapContentWidth(Alignment.CenterHorizontally)
                    .widthIn(max = DetailContentMaxWidth),
                contentPadding = PaddingValues(
                    start = responsive.horizontalPadding,
                    end = responsive.horizontalPadding,
                    top = responsive.mediumPadding,
                    bottom = responsive.xlargePadding
                ),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                itemsIndexed(episodes, key = { index, _ -> index }) { _, episode ->
                    EpisodeRow(
                        episode = episode,
                        onClick = { url -> urlOpener.openUrl(url) },
                        onFavoriteToggle = {
                            viewModel.toggleEpisodeFavorite(it.key, it.title.orEmpty(), it.thumbnail)
                        }
                    )
                }
            }
        }
    }
}

fun detailViewModelKey(mediaId: Int, mediaType: MediaType): String = "detail_${mediaId}_${mediaType.name}"
