package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.core.error.ErrorType
import com.yumedev.seijakulistkmp.core.error.ErrorUiMapper
import com.yumedev.seijakulistkmp.core.utils.rememberImageColors
import com.yumedev.seijakulistkmp.core.utils.rememberShareHelper
import com.yumedev.seijakulistkmp.core.utils.rememberUrlOpener
import com.yumedev.seijakulistkmp.features.character.presentation.CharacterScreen
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.components.*
import com.yumedev.seijakulistkmp.features.detail.presentation.mapper.toUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.model.DetailStrings
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaDetailUiModel
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.progressUndoMessage
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertCircle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.components.AppSnackbarHost

data class DetailScreen(
    val mediaId: Int,
    val mediaType: MediaType
) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<DetailViewModel>(key = "detail_${mediaId}_${mediaType.name}")
        val state by viewModel.state.collectAsState()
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
                ErrorContent(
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
                    showDeleteDialog = state.showDeleteDialog,
                    snackbarHostState = snackbarHostState,
                    onBackClick = { navigator.pop() },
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
                    onAddToListClick = { viewModel.toggleFavorite() },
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
                    onSeeAllChaptersClick = { /* TODO: Navigate to chapters list */ },
                    onChapterClick = { /* TODO: Navigate to chapter/episode */ },
                    onEpisodeFavoriteToggle = { episodeNumber, episodeTitle, thumbnailUrl ->
                        viewModel.toggleEpisodeFavorite(episodeNumber, episodeTitle, thumbnailUrl)
                    },
                    onImageClick = { /* TODO: Open image viewer */ },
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
                LoadingContent(onBack = { navigator.pop() })
            }
        }
    }
}

@Composable
private fun LoadingContent(onBack: () -> Unit) {
    val responsive = ResponsiveTheme.values

    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = onBack,
                onFavoriteClick = {},
                onShareClick = {},
                isFavorite = false,
                title = null
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = responsive.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(responsive.largePadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ShimmerBox(
                    modifier = Modifier
                        .width(responsive.cardWidth)
                        .height(responsive.cardImageHeight)
                        .clip(SmoothCornerShape(responsive.cornerRadius))
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(responsive.largeIconSize / 2)
                            .clip(SmoothCornerShape(responsive.mediumPadding))
                    )
                }

                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(responsive.largePadding)
                        .clip(SmoothCornerShape(responsive.mediumPadding))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    repeat(3) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = SmoothCornerShape(responsive.cornerRadius)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = responsive.largePadding),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                            ) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .size(responsive.minTouchTarget, responsive.iconSize)
                                        .clip(SmoothCornerShape(responsive.mediumPadding))
                                )
                                ShimmerBox(
                                    modifier = Modifier
                                        .size(responsive.minTouchTarget + responsive.mediumPadding, responsive.largePadding)
                                        .clip(SmoothCornerShape(responsive.mediumPadding))
                                )
                            }
                        }
                    }
                }

                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(responsive.buttonHeight)
                        .clip(RoundedCornerShape(50))
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = responsive.horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
            ) {
                ShimmerBox(
                    modifier = Modifier
                        .width(responsive.minTouchTarget * 2.5f)
                        .height(responsive.iconSize)
                        .clip(SmoothCornerShape(responsive.mediumPadding))
                )
                repeat(4) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(responsive.largePadding)
                            .clip(SmoothCornerShape(responsive.mediumPadding))
                    )
                }
            }

            Spacer(modifier = Modifier.height(responsive.largePadding))
        }
    }
}

@Composable
private fun ShimmerBox(modifier: Modifier = Modifier) {
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = androidx.compose.ui.geometry.Offset(translateAnim.value - 1000f, 0f),
        end = androidx.compose.ui.geometry.Offset(translateAnim.value, 0f)
    )

    Box(
        modifier = modifier.background(brush)
    )
}

@Composable
private fun ErrorContent(
    error: ErrorType,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    val responsive = ResponsiveTheme.values

    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = onBack,
                onFavoriteClick = {},
                onShareClick = {},
                isFavorite = false,
                title = null
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(responsive.largePadding),
                modifier = Modifier.padding(responsive.xlargePadding)
            ) {
                Icon(
                    imageVector = TablerIcons.Outlined.AlertCircle,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = stringResource(ErrorUiMapper.mapToStringResource(error)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(onClick = onRetry) {
                    Text(stringResource(Res.string.retry))
                }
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
        votes = stringResource(Res.string.detail_votes, ""),
        timeMinutes = stringResource(Res.string.detail_time_minutes),
        timeHours = stringResource(Res.string.detail_time_hours),
        timeDays = stringResource(Res.string.detail_time_days),
        characterRoleMain = stringResource(Res.string.character_role_main),
        characterRoleSupporting = stringResource(Res.string.character_role_supporting),
        infoType = stringResource(Res.string.detail_info_type),
        infoVolumes = stringResource(Res.string.detail_info_volumes),
        infoStatus = stringResource(Res.string.detail_info_status),
        infoChapters = stringResource(Res.string.detail_info_chapters),
        infoEpisodes = stringResource(Res.string.detail_info_episodes),
        infoPublication = stringResource(Res.string.detail_info_publication),
        infoSerialization = stringResource(Res.string.detail_info_serialization),
        infoAuthor = stringResource(Res.string.detail_info_author),
        infoArt = stringResource(Res.string.detail_info_art),
        infoDemographic = stringResource(Res.string.detail_info_demographic),
        infoLicense = stringResource(Res.string.detail_info_license),
        infoStudio = stringResource(Res.string.detail_info_studio)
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
    showDeleteDialog: Boolean,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    onAddToListClick: () -> Unit,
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
    onSeeAllChaptersClick: () -> Unit,
    onChapterClick: (Int) -> Unit,
    onEpisodeFavoriteToggle: (Int, String, String?) -> Unit,
    onImageClick: (String) -> Unit,
    onExternalLinkClick: (String?) -> Unit,
    onTrailerClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddToListBottomSheet by remember { mutableStateOf(false) }
    var showProgressInput by rememberSaveable { mutableStateOf(false) }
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
    val scrollState = rememberScrollState()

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

    val imageColors = rememberImageColors(
        imageUrl = mediaDetail.coverImageUrl,
        fallbackColor = MaterialTheme.colorScheme.surfaceVariant
    )

    val dominantColor = imageColors.value.dominant

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val openAddToList = { showAddToListBottomSheet = true }

    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = onBackClick,
                onFavoriteClick = onFavoriteClick,
                onShareClick = onShareClick,
                isFavorite = mediaDetail.isFavorite,
                title = mediaDetail.title,
                backgroundColor = dominantColor,
                scrollBehavior = scrollBehavior
            )
        },
        floatingActionButton = {
            if (!mediaDetail.isInList) {
                DetailAddToListFab(onClick = openAddToList)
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
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(bottom = if (listEntry != null || !mediaDetail.isInList) 100.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
            ) {
                DetailHeader(
                    coverImageUrl = mediaDetail.coverImageUrl,
                    typeLabel = mediaDetail.typeLabel,
                    demographic = mediaDetail.demographic,
                    title = mediaDetail.title,
                    titleNative = mediaDetail.titleNative,
                    metadataText = mediaDetail.headerMetadata,
                    formattedScore = mediaDetail.formattedScore,
                    formattedVotes = mediaDetail.formattedVotes,
                    rankingText = mediaDetail.rankingText,
                    popularityText = mediaDetail.popularityText,
                    nextAiringText = mediaDetail.nextAiringText
                )

                DetailSynopsis(
                    synopsis = mediaDetail.description
                )

                DetailGenres(
                    genres = mediaDetail.genres
                )

                DetailInformation(
                    items = mediaDetail.informationItems
                )

                mediaDetail.trailer?.let { trailer ->
                    DetailTrailer(
                        trailer = trailer,
                        onTrailerClick = onTrailerClick
                    )
                }

                DetailCharacters(
                    characters = mediaDetail.characters,
                    onCharacterClick = onCharacterClick
                )

                if (mediaDetail.type == MediaType.ANIME) {
                    DetailExternalLinks(
                        links = mediaDetail.externalLinks,
                        onLinkClick = onExternalLinkClick
                    )
                }

                DetailChaptersList(
                    type = mediaDetail.type,
                    chapters = mediaDetail.chaptersList,
                    episodes = mediaDetail.episodesList,
                    totalCount = mediaDetail.totalChapters ?: mediaDetail.totalEpisodes,
                    onSeeAllClick = onSeeAllChaptersClick,
                    onItemClick = onChapterClick,
                    onEpisodeFavoriteToggle = onEpisodeFavoriteToggle
                )

                DetailImagesGrid(
                    images = mediaDetail.images,
                    onImageClick = onImageClick
                )

                Spacer(modifier = Modifier.height(responsive.largePadding))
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
