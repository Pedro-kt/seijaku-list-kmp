package com.yumedev.seijakulistkmp.features.detail.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.ScreenKey
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.core.utils.rememberShareHelper
import com.yumedev.seijakulistkmp.core.utils.rememberUrlOpener
import com.yumedev.seijakulistkmp.features.character.presentation.CharacterScreen
import com.yumedev.seijakulistkmp.features.search.presentation.browse.SearchBrowseScreen
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.toCore
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.components.*
import com.yumedev.seijakulistkmp.features.detail.presentation.mapper.toUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.model.DetailStrings
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaCardUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaDetailUiModel
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoMessage
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.components.AppSnackbarHost

data class DetailScreen(
    val mediaId: Int,
    val mediaType: MediaType
) : Screen {

    override val key: ScreenKey = uniqueScreenKey

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<DetailViewModel>(key = detailViewModelKey(mediaId, mediaType))
        val state by viewModel.state.collectAsState()
        val nowSeconds by viewModel.nowSeconds.collectAsStateWithLifecycle()
        val urlOpener = rememberUrlOpener()
        val shareHelper = rememberShareHelper()
        val snackbarHostState = remember { SnackbarHostState() }

        val errorStatusChange = stringResource(Res.string.detail_error_status_change)
        val errorInvalidScore = stringResource(Res.string.detail_error_invalid_score)
        val errorNoteTooLong = stringResource(Res.string.detail_error_note_too_long)
        val errorSaveFailed = stringResource(Res.string.detail_error_save_failed)
        val errorDeleteFailed = stringResource(Res.string.detail_error_delete_failed)
        val validationProgressZeroPlanning = stringResource(Res.string.detail_validation_progress_zero_planning)
        val validationProgressComplete = stringResource(Res.string.detail_validation_progress_complete)
        val validationProgressNegative = stringResource(Res.string.detail_validation_progress_negative)
        val validationProgressExceedsMax = stringResource(Res.string.detail_validation_progress_exceeds_max)
        val validationProgressExceedsTotal = stringResource(Res.string.detail_validation_progress_exceeds_total)
        val undoLabel = stringResource(Res.string.progress_undo)
        val undoScope = rememberCoroutineScope()

        LaunchedEffect(mediaId, mediaType) {
            viewModel.loadMediaDetail(mediaId, mediaType)
        }

        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                when (event) {
                    is DetailEvent.ShowError -> {
                        val message = when {
                            event.message.startsWith("detail_error_status_change|") -> {
                                val param = event.message.substringAfter("|")
                                errorStatusChange.replace("%1\$s", param)
                            }
                            event.message == "detail_error_invalid_score" -> errorInvalidScore
                            event.message == "detail_error_note_too_long" -> errorNoteTooLong
                            event.message.startsWith("detail_error_save_failed|") -> {
                                val param = event.message.substringAfter("|")
                                errorSaveFailed.replace("%1\$s", param)
                            }
                            event.message.startsWith("detail_error_delete_failed|") -> {
                                val param = event.message.substringAfter("|")
                                errorDeleteFailed.replace("%1\$s", param)
                            }
                            event.message == "detail_validation_progress_zero_planning" -> validationProgressZeroPlanning
                            event.message == "detail_validation_progress_complete" -> validationProgressComplete
                            event.message == "detail_validation_progress_negative" -> validationProgressNegative
                            event.message.startsWith("detail_validation_progress_exceeds_max|") -> {
                                val param = event.message.substringAfter("|")
                                validationProgressExceedsMax.replace("%1\$d", param)
                            }
                            event.message == "detail_validation_progress_exceeds_total" -> validationProgressExceedsTotal
                            else -> event.message
                        }
                        snackbarHostState.showSnackbar(
                            message = message,
                            duration = SnackbarDuration.Short
                        )
                    }
                    is DetailEvent.ShowSuccess -> {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short
                        )
                    }
                    is DetailEvent.NavigateBack -> {
                        navigator.pop()
                    }
                    is DetailEvent.ShowUndo -> {
                        undoScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = progressUndoMessage(event.info),
                                actionLabel = undoLabel,
                                duration = SnackbarDuration.Long
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                viewModel.undoLastJump()
                            }
                        }
                    }
                }
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                viewModel.confirmProgress()
            }
        }

        when {
            state.error != null -> {
                DetailError(
                    error = state.error!!,
                    onRetry = { viewModel.retry(mediaId, mediaType) },
                    onBack = { navigator.pop() }
                )
            }
            state.mediaDetail != null -> {
                val mediaDetailUi = rememberMediaDetailUiModel(state.mediaDetail!!)

                DetailScreenContent(
                    mediaDetail = mediaDetailUi,
                    listEntry = state.listEntry,
                    temporaryProgress = state.temporaryProgress,
                    latestReleased = state.latestReleased,
                    isStale = state.isStale,
                    nowSeconds = nowSeconds,
                    showDeleteDialog = state.showDeleteDialog,
                    snackbarHostState = snackbarHostState,
                    onBackClick = { navigator.pop() },
                    onRetry = { viewModel.retry(mediaId, mediaType) },
                    onFavoriteClick = { viewModel.toggleFavorite() },
                    onShareClick = {
                        val typeText = if (mediaDetailUi.type == MediaType.ANIME) "anime" else "manga"
                        val shareText = buildString {
                            append(mediaDetailUi.title)
                            append("\n\n")
                            append("https://anilist.co/$typeText/${mediaDetailUi.id}")
                        }
                        shareHelper.shareText(shareText, mediaDetailUi.title)
                    },
                    onSaveToList = { status, progress, progressVolumes, score, note, startDate, rewatches, priority ->
                        viewModel.saveToList(status, progress, progressVolumes, score, note, startDate, rewatches, priority)
                    },
                    onProgressAction = { viewModel.performProgressAction() },
                    onDecrementProgress = { viewModel.decrementProgress() },
                    onSetProgress = { target -> viewModel.setProgressTo(target) },
                    onCatchUp = { viewModel.catchUp() },
                    onStatusChange = { status -> viewModel.changeStatus(status) },
                    onDeleteClick = { viewModel.showDeleteDialog() },
                    onDismissDeleteDialog = { viewModel.dismissDeleteDialog() },
                    onConfirmDelete = { viewModel.deleteFromList() },
                    onCharacterClick = { characterId ->
                        navigator.push(CharacterScreen(characterId))
                    },
                    onGenreClick = { genre ->
                        navigator.push(SearchBrowseScreen.mediaGenre(genre, mediaType.toCore()))
                    },
                    onTagClick = { tag ->
                        navigator.push(SearchBrowseScreen.mediaTag(tag, mediaType.toCore()))
                    },
                    onMediaClick = { media ->
                        navigator.push(DetailScreen(media.id, media.type))
                    },
                    onSeeAllEpisodesClick = { navigator.push(DetailEpisodesScreen(mediaId, mediaType)) },
                    onEpisodeClick = { url -> urlOpener.openUrl(url) },
                    onEpisodeFavoriteToggle = { episodeNumber, episodeTitle, thumbnailUrl ->
                        viewModel.toggleEpisodeFavorite(episodeNumber, episodeTitle, thumbnailUrl)
                    },
                    onExternalLinkClick = { url -> url?.let { urlOpener.openUrl(it) } },
                    onTrailerClick = { id, site ->
                        val url = when (site.lowercase()) {
                            "youtube" -> "https://www.youtube.com/watch?v=$id"
                            "dailymotion" -> "https://www.dailymotion.com/video/$id"
                            else -> "https://www.youtube.com/watch?v=$id"
                        }
                        urlOpener.openUrl(url)
                    }
                )
            }
            else -> {
                DetailSkeleton(onBack = { navigator.pop() })
            }
        }
    }
}

@Composable
private fun rememberMediaDetailUiModel(mediaDetail: MediaDetail): MediaDetailUiModel {
    val primaryColor = MaterialTheme.colorScheme.primary

    val strings = DetailStrings(
        statusFinished = stringResource(Res.string.status_finished),
        statusAiring = stringResource(Res.string.status_airing),
        statusNotYetAired = stringResource(Res.string.status_not_yet_aired),
        statusCancelled = stringResource(Res.string.status_cancelled),
        statusHiatus = stringResource(Res.string.status_hiatus),
        statusPublishing = stringResource(Res.string.status_publishing),
        statusNotYetReleased = stringResource(Res.string.status_not_yet_released),
        formatLabels = mapOf(
            "TV" to stringResource(Res.string.format_tv),
            "TV_SHORT" to stringResource(Res.string.format_tv_short),
            "MOVIE" to stringResource(Res.string.format_movie),
            "SPECIAL" to stringResource(Res.string.format_special),
            "OVA" to stringResource(Res.string.format_ova),
            "ONA" to stringResource(Res.string.format_ona),
            "MUSIC" to stringResource(Res.string.format_music),
            "MANGA" to stringResource(Res.string.format_manga),
            "NOVEL" to stringResource(Res.string.format_light_novel),
            "ONE_SHOT" to stringResource(Res.string.format_one_shot)
        ),
        seasonLabels = mapOf(
            "WINTER" to stringResource(Res.string.season_winter),
            "SPRING" to stringResource(Res.string.season_spring),
            "SUMMER" to stringResource(Res.string.season_summer),
            "FALL" to stringResource(Res.string.season_fall)
        ),
        favouritesLabel = stringResource(Res.string.detail_favorites_label),
        periodRankRated = stringResource(Res.string.detail_period_rank_rated),
        periodRankPopular = stringResource(Res.string.detail_period_rank_popular),
        characterRoleMain = stringResource(Res.string.character_role_main),
        characterRoleSupporting = stringResource(Res.string.character_role_supporting),
        infoFormat = stringResource(Res.string.detail_info_format),
        infoVolumes = stringResource(Res.string.detail_info_volumes),
        infoChapters = stringResource(Res.string.detail_info_chapters),
        infoEpisodes = stringResource(Res.string.detail_info_episodes),
        infoDuration = stringResource(Res.string.detail_info_duration),
        durationMinutes = stringResource(Res.string.detail_duration_minutes),
        infoStartDate = stringResource(Res.string.detail_info_start_date),
        infoEndDate = stringResource(Res.string.detail_info_end_date),
        infoSeason = stringResource(Res.string.detail_info_season),
        infoSource = stringResource(Res.string.detail_info_source),
        infoCountry = stringResource(Res.string.detail_info_country),
        sourceLabels = mapOf(
            "ORIGINAL" to stringResource(Res.string.source_original),
            "MANGA" to stringResource(Res.string.source_manga),
            "LIGHT_NOVEL" to stringResource(Res.string.source_light_novel),
            "VISUAL_NOVEL" to stringResource(Res.string.source_visual_novel),
            "VIDEO_GAME" to stringResource(Res.string.source_video_game),
            "NOVEL" to stringResource(Res.string.source_novel),
            "WEB_NOVEL" to stringResource(Res.string.source_web_novel),
            "ANIME" to stringResource(Res.string.source_anime),
            "DOUJINSHI" to stringResource(Res.string.source_doujinshi),
            "OTHER" to stringResource(Res.string.source_other)
        ),
        countryLabels = mapOf(
            "JP" to stringResource(Res.string.country_japan),
            "KR" to stringResource(Res.string.country_south_korea),
            "CN" to stringResource(Res.string.country_china),
            "TW" to stringResource(Res.string.country_taiwan)
        ),
        relationLabels = mapOf(
            "PREQUEL" to stringResource(Res.string.relation_prequel),
            "SEQUEL" to stringResource(Res.string.relation_sequel),
            "PARENT" to stringResource(Res.string.relation_parent),
            "SIDE_STORY" to stringResource(Res.string.relation_side_story),
            "SPIN_OFF" to stringResource(Res.string.relation_spin_off),
            "ADAPTATION" to stringResource(Res.string.relation_adaptation),
            "SOURCE" to stringResource(Res.string.relation_source),
            "ALTERNATIVE" to stringResource(Res.string.relation_alternative),
            "SUMMARY" to stringResource(Res.string.relation_summary),
            "COMPILATION" to stringResource(Res.string.relation_compilation),
            "CONTAINS" to stringResource(Res.string.relation_contains),
            "CHARACTER" to stringResource(Res.string.relation_character),
            "OTHER" to stringResource(Res.string.relation_other)
        ),
        infoAuthor = stringResource(Res.string.detail_info_author),
        infoArt = stringResource(Res.string.detail_info_art),
        infoDemographic = stringResource(Res.string.detail_info_demographic),
        infoStudio = stringResource(Res.string.detail_info_studio),
        monthNames = listOf(
            stringResource(Res.string.month_january),
            stringResource(Res.string.month_february),
            stringResource(Res.string.month_march),
            stringResource(Res.string.month_april),
            stringResource(Res.string.month_may),
            stringResource(Res.string.month_june),
            stringResource(Res.string.month_july),
            stringResource(Res.string.month_august),
            stringResource(Res.string.month_september),
            stringResource(Res.string.month_october),
            stringResource(Res.string.month_november),
            stringResource(Res.string.month_december)
        )
    )

    return remember(mediaDetail, strings, primaryColor) {
        mediaDetail.toUiModel(strings, primaryColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreenContent(
    mediaDetail: MediaDetailUiModel,
    listEntry: com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry?,
    temporaryProgress: Int?,
    latestReleased: Int?,
    isStale: Boolean,
    nowSeconds: Long,
    showDeleteDialog: Boolean,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveToList: (MediaListStatus, Int, Int?, Float?, String, String?, Int, MediaListPriority) -> Unit,
    onProgressAction: () -> Unit,
    onDecrementProgress: () -> Unit,
    onSetProgress: (Int) -> Unit,
    onCatchUp: () -> Unit,
    onStatusChange: (MediaListStatus) -> Unit,
    onDeleteClick: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDelete: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onGenreClick: (String) -> Unit,
    onTagClick: (String) -> Unit,
    onMediaClick: (MediaCardUiModel) -> Unit,
    onSeeAllEpisodesClick: () -> Unit,
    onEpisodeClick: (String) -> Unit,
    onEpisodeFavoriteToggle: (Int, String, String?) -> Unit,
    onExternalLinkClick: (String?) -> Unit,
    onTrailerClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddToListBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showProgressInput by rememberSaveable { mutableStateOf(false) }
    var viewerImage by rememberSaveable { mutableStateOf<DetailImageKind?>(null) }
    val coreMediaType = when (mediaDetail.type) {
        MediaType.ANIME -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME
        MediaType.MANGA -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA
    }

    if (showProgressInput && listEntry != null) {
        val total = when (coreMediaType) {
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> mediaDetail.totalEpisodes
            com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> mediaDetail.totalChapters
        }
        ProgressInputDialog(
            title = stringResource(
                when (coreMediaType) {
                    com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> Res.string.progress_input_title_episode
                    com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> Res.string.progress_input_title_chapter
                }
            ),
            initialValue = temporaryProgress ?: listEntry.progress,
            max = MediaListValidator.getMaxAllowedProgress(total, mediaDetail.status, latestReleased),
            unit = when (coreMediaType) {
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME -> stringResource(Res.string.episodes_suffix)
                com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA -> stringResource(Res.string.chapters_short).lowercase()
            },
            total = total,
            onConfirm = { target ->
                showProgressInput = false
                onSetProgress(target)
            },
            onDismiss = { showProgressInput = false }
        )
    }
    val listState = rememberLazyListState()

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text(stringResource(Res.string.list_delete_confirm_title)) },
            text = { Text(stringResource(Res.string.list_delete_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(Res.string.list_delete_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text(stringResource(Res.string.list_cancel))
                }
            }
        )
    }
    val responsive = ResponsiveTheme.values
    val density = LocalDensity.current
    var progressCardHeight by remember { mutableStateOf(0.dp) }
    var fabHeight by remember { mutableStateOf(0.dp) }

    val topBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState)

    LaunchedEffect(listState, topBarState) {
        snapshotFlow {
            val scrolled = if (listState.firstVisibleItemIndex == 0) {
                listState.firstVisibleItemScrollOffset.toFloat()
            } else {
                Float.MAX_VALUE
            }
            scrolled to topBarState.heightOffsetLimit
        }.collect { (scrolled, limit) ->
            topBarState.heightOffset = (-scrolled).coerceAtLeast(limit)
        }
    }
    val openAddToList = { showAddToListBottomSheet = true }

    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = onBackClick,
                onFavoriteClick = onFavoriteClick,
                onShareClick = onShareClick,
                isFavorite = mediaDetail.isFavorite,
                title = mediaDetail.title,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            if (!mediaDetail.isInList) {
                DetailAddToListFab(
                    onClick = openAddToList,
                    modifier = Modifier.onSizeChanged { size ->
                        fabHeight = with(density) { size.height.toDp() }
                    }
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        snackbarHost = {
            AppSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(
                    bottom = if (listEntry != null) progressCardHeight + responsive.mediumPadding else 0.dp
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        val collapseRange = -topBarState.heightOffsetLimit
        val collapsedOffset = if (collapseRange < Float.MAX_VALUE) {
            with(density) { (-topBarState.heightOffset).coerceIn(0f, collapseRange).toDp() }
        } else {
            0.dp
        }
        val expandedTopBarHeight = paddingValues.calculateTopPadding() + collapsedOffset

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            val bottomPadding = when {
                listEntry != null -> progressCardHeight + responsive.mediumPadding * 2
                !mediaDetail.isInList -> fabHeight + responsive.largePadding * 2
                else -> responsive.largePadding
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
            ) {
                item(key = "hero", contentType = "hero") {
                    DetailHero(
                        coverImageUrl = mediaDetail.coverImageUrl,
                        bannerImageUrl = mediaDetail.bannerImageUrl,
                        titleNative = mediaDetail.titleNative,
                        metadata = mediaDetail.heroMetadata,
                        topBarHeight = expandedTopBarHeight,
                        mediaType = coreMediaType,
                        listStatus = listEntry?.status,
                        listScore = listEntry?.score,
                        onImageClick = { kind -> viewerImage = kind }
                    )
                }

                if (isStale) {
                    item(key = "stale", contentType = "stale") {
                        DetailContentWidth {
                            DetailStaleBanner(onRetry = onRetry)
                        }
                    }
                }

                val nextEpisode = mediaDetail.nextAiringEpisode
                val nextAiringAt = mediaDetail.nextAiringAt
                if (nextEpisode != null && nextAiringAt != null && nextAiringAt > nowSeconds) {
                    item(key = "next_airing", contentType = "next_airing") {
                        DetailContentWidth {
                            DetailNextAiring(
                                episode = nextEpisode,
                                airingAt = nextAiringAt,
                                nowSeconds = nowSeconds
                            )
                        }
                    }
                }

                mediaDetail.stats?.let { stats ->
                    item(key = "stats", contentType = "stats") {
                        DetailContentWidth {
                            DetailStats(stats = stats)
                        }
                    }
                }

                if (mediaDetail.synopsis.isNotEmpty()) {
                    item(key = "synopsis", contentType = "synopsis") {
                        DetailContentWidth {
                            DetailSynopsis(segments = mediaDetail.synopsis)
                        }
                    }
                }

                if (mediaDetail.genres.isNotEmpty()) {
                    item(key = "genres", contentType = "genres") {
                        DetailContentWidth {
                            DetailGenres(
                                genres = mediaDetail.genres,
                                onGenreClick = onGenreClick
                            )
                        }
                    }
                }

                if (mediaDetail.tags.isNotEmpty()) {
                    item(key = "tags", contentType = "tags") {
                        DetailContentWidth {
                            DetailTags(
                                tags = mediaDetail.tags,
                                onTagClick = onTagClick
                            )
                        }
                    }
                }

                if (mediaDetail.informationItems.isNotEmpty()) {
                    item(key = "information", contentType = "information") {
                        DetailContentWidth {
                            DetailInformation(items = mediaDetail.informationItems)
                        }
                    }
                }

                mediaDetail.trailer?.let { trailer ->
                    item(key = "trailer", contentType = "trailer") {
                        DetailContentWidth {
                            DetailTrailer(
                                trailer = trailer,
                                onTrailerClick = onTrailerClick
                            )
                        }
                    }
                }

                if (mediaDetail.characters.isNotEmpty()) {
                    item(key = "characters", contentType = "characters") {
                        DetailFullBleed { inset ->
                            DetailCharacters(
                                characters = mediaDetail.characters,
                                onCharacterClick = onCharacterClick,
                                contentInset = inset
                            )
                        }
                    }
                }

                if (mediaDetail.externalLinks.isNotEmpty()) {
                    item(key = "links", contentType = "links") {
                        DetailContentWidth {
                            DetailExternalLinks(
                                links = mediaDetail.externalLinks,
                                mediaType = mediaDetail.type,
                                onLinkClick = onExternalLinkClick
                            )
                        }
                    }
                }

                if (mediaDetail.type == MediaType.ANIME && mediaDetail.episodesList.isNotEmpty()) {
                    item(key = "episodes", contentType = "episodes") {
                        DetailContentWidth {
                            DetailEpisodesPreview(
                                episodes = mediaDetail.episodesList,
                                onSeeAllClick = onSeeAllEpisodesClick,
                                onEpisodeClick = onEpisodeClick,
                                onFavoriteToggle = { episode ->
                                    onEpisodeFavoriteToggle(episode.key, episode.title.orEmpty(), episode.thumbnail)
                                }
                            )
                        }
                    }
                }

                if (mediaDetail.relations.isNotEmpty()) {
                    item(key = "relations", contentType = "carousel") {
                        DetailFullBleed { inset ->
                            DetailMediaCarousel(
                                title = stringResource(Res.string.detail_relations),
                                items = mediaDetail.relations,
                                onItemClick = onMediaClick,
                                contentInset = inset
                            )
                        }
                    }
                }

                if (mediaDetail.recommendations.isNotEmpty()) {
                    item(key = "recommendations", contentType = "carousel") {
                        DetailFullBleed { inset ->
                            DetailMediaCarousel(
                                title = stringResource(Res.string.detail_recommendations),
                                items = mediaDetail.recommendations,
                                onItemClick = onMediaClick,
                                contentInset = inset
                            )
                        }
                    }
                }
            }

            listEntry?.let { entry ->
                MediaProgressCard(
                    entry = entry,
                    mediaType = when (mediaDetail.type) {
                        MediaType.ANIME -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME
                        MediaType.MANGA -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA
                    },
                    mediaStatus = mediaDetail.status,
                    totalEpisodes = mediaDetail.totalEpisodes,
                    totalChapters = mediaDetail.totalChapters,
                    temporaryProgress = temporaryProgress,
                    latestReleased = latestReleased,
                    onProgressAction = onProgressAction,
                    onDecrementProgress = onDecrementProgress,
                    onStatusSelected = onStatusChange,
                    onEditClick = { showAddToListBottomSheet = true },
                    onWriteProgress = { showProgressInput = true },
                    onCatchUp = onCatchUp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = responsive.horizontalPadding)
                        .padding(bottom = responsive.mediumPadding)
                        .zIndex(1f)
                        .onSizeChanged { size ->
                            progressCardHeight = with(density) { size.height.toDp() }
                        }
                )
            }
        }

        viewerImage?.let { kind ->
            val imageUrl = when (kind) {
                DetailImageKind.BANNER -> mediaDetail.bannerImageUrl
                DetailImageKind.COVER -> mediaDetail.coverImageUrl
            }
            if (imageUrl != null) {
                DetailImageViewer(
                    imageUrl = imageUrl,
                    description = stringResource(
                        when (kind) {
                            DetailImageKind.BANNER -> Res.string.detail_banner_image
                            DetailImageKind.COVER -> Res.string.detail_cover_image
                        },
                        mediaDetail.title
                    ),
                    onDismiss = { viewerImage = null }
                )
            }
        }

        if (showAddToListBottomSheet) {
            AddToListBottomSheet(
                mediaTitle = mediaDetail.title,
                mediaType = when (mediaDetail.type) {
                    MediaType.ANIME -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.ANIME
                    MediaType.MANGA -> com.yumedev.seijakulistkmp.core.domain.model.MediaType.MANGA
                },
                mediaStatus = listEntry?.mediaStatus ?: mediaDetail.status,
                totalEpisodes = mediaDetail.totalEpisodes,
                totalChapters = mediaDetail.totalChapters,
                totalVolumes = mediaDetail.totalVolumes,
                currentProgress = temporaryProgress ?: listEntry?.progress ?: 0,
                currentProgressVolumes = listEntry?.progressVolumes,
                currentScore = listEntry?.score,
                currentStatus = listEntry?.status,
                currentNote = listEntry?.notes ?: "",
                currentStartDate = listEntry?.startDate,
                currentRewatches = listEntry?.repeatCount ?: 0,
                currentPriority = listEntry?.priority ?: MediaListPriority.MEDIUM,
                latestReleased = latestReleased,
                onDismiss = { showAddToListBottomSheet = false },
                onSave = { status, progress, progressVolumes, score, note, startDate, rewatches, priority ->
                    onSaveToList(status, progress, progressVolumes, score, note, startDate, rewatches, priority)
                },
                onDelete = if (listEntry != null) onDeleteClick else null
            )
        }
    }
}
