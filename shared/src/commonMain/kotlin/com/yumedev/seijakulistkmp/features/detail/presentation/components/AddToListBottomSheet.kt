package com.yumedev.seijakulistkmp.features.detail.presentation.components

import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ProgressNumberField
import androidx.compose.ui.graphics.vector.ImageVector
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Star
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.PlayerPause
import dev.seyfarth.tablericons.outlined.PlayerPlay
import dev.seyfarth.tablericons.outlined.Plus
import dev.seyfarth.tablericons.outlined.Repeat
import dev.seyfarth.tablericons.outlined.Star
import dev.seyfarth.tablericons.outlined.Trash
import dev.seyfarth.tablericons.outlined.X
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.components.ExpressiveLinearProgress
import com.yumedev.seijakulistkmp.ui.components.ExpressiveFilterChip
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

private fun shouldShowProgress(status: MediaListStatus): Boolean {
    return status == MediaListStatus.CURRENT || status == MediaListStatus.REPEATING
}

private fun shouldShowScore(status: MediaListStatus): Boolean {
    return status != MediaListStatus.PLANNING
}


private fun shouldShowRewatches(status: MediaListStatus): Boolean {
    return status == MediaListStatus.COMPLETED || status == MediaListStatus.REPEATING
}

private fun shouldShowPriority(status: MediaListStatus): Boolean {
    return status == MediaListStatus.PLANNING
}

private fun getDefaultStatus(mediaType: MediaType, mediaStatus: String?): MediaListStatus {
    return when {
        mediaStatus == "RELEASING" || mediaStatus == "PUBLISHING" -> MediaListStatus.CURRENT
        mediaStatus == "FINISHED" -> MediaListStatus.COMPLETED
        else -> MediaListStatus.PLANNING
    }
}

private fun getStatusOptions(mediaType: MediaType, mediaStatus: String?): List<MediaListStatus> {
    return MediaListValidator.getAvailableStatuses(mediaStatus, mediaType)
}

private fun isStatusEnabled(status: MediaListStatus, mediaStatus: String?): Boolean {
    return MediaListValidator.isStatusAllowed(status, mediaStatus)
}

@Composable
private fun getStatusLabel(status: MediaListStatus, isAnime: Boolean): String {
    return when (status) {
        MediaListStatus.CURRENT -> if (isAnime) {
            stringResource(Res.string.list_status_watching)
        } else {
            stringResource(Res.string.list_status_reading)
        }
        MediaListStatus.COMPLETED -> stringResource(Res.string.list_status_completed)
        MediaListStatus.PLANNING -> if (isAnime) {
            stringResource(Res.string.list_status_plan_to_watch)
        } else {
            stringResource(Res.string.list_status_plan_to_read)
        }
        MediaListStatus.PAUSED -> stringResource(Res.string.list_status_paused)
        MediaListStatus.DROPPED -> stringResource(Res.string.list_status_dropped)
        MediaListStatus.REPEATING -> if (isAnime) {
            stringResource(Res.string.list_status_repeating)
        } else {
            stringResource(Res.string.list_status_rereading)
        }
    }
}

private fun getStatusIcon(status: MediaListStatus): ImageVector {
    return when (status) {
        MediaListStatus.CURRENT -> TablerIcons.Outlined.PlayerPlay
        MediaListStatus.COMPLETED -> TablerIcons.Outlined.Check
        MediaListStatus.PLANNING -> TablerIcons.Outlined.Clock
        MediaListStatus.PAUSED -> TablerIcons.Outlined.PlayerPause
        MediaListStatus.DROPPED -> TablerIcons.Outlined.X
        MediaListStatus.REPEATING -> TablerIcons.Outlined.Repeat
    }
}

@Composable
private fun getPriorityLabel(priority: MediaListPriority): String {
    return when (priority) {
        MediaListPriority.HIGH -> stringResource(Res.string.list_priority_high)
        MediaListPriority.MEDIUM -> stringResource(Res.string.list_priority_medium)
        MediaListPriority.LOW -> stringResource(Res.string.list_priority_low)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddToListBottomSheet(
    mediaTitle: String,
    mediaType: MediaType,
    mediaStatus: String?,
    totalEpisodes: Int?,
    totalChapters: Int?,
    totalVolumes: Int? = null,
    currentProgress: Int = 0,
    currentProgressVolumes: Int? = null,
    currentScore: Float? = null,
    currentStatus: MediaListStatus? = null,
    currentNote: String = "",
    currentStartDate: String? = null,
    currentRewatches: Int = 0,
    currentPriority: MediaListPriority = MediaListPriority.MEDIUM,
    latestReleased: Int? = null,
    onDismiss: () -> Unit,
    onSave: (
        status: MediaListStatus,
        progress: Int,
        progressVolumes: Int?,
        score: Float?,
        note: String,
        startDate: String?,
        rewatches: Int,
        priority: MediaListPriority
    ) -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null
) {
    val isAnime = mediaType == MediaType.ANIME
    val totalProgress = if (isAnime) totalEpisodes else totalChapters
    val maxProgress = MediaListValidator.getMaxAllowedProgress(totalProgress, mediaStatus, latestReleased)
    val maxVolumes = maxOf(
        totalVolumes ?: MediaListValidator.MAX_UNKNOWN_PROGRESS,
        currentProgressVolumes ?: 0
    )
    var isProgressInputValid by remember { mutableStateOf(true) }
    var isVolumesInputValid by remember { mutableStateOf(true) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var selectedStatus by remember(currentStatus, mediaType, mediaStatus) {
        mutableStateOf(currentStatus ?: getDefaultStatus(mediaType, mediaStatus))
    }

    var progress by remember(currentProgress, selectedStatus, totalProgress) {
        val initialProgress = when {
            currentProgress > 0 -> currentProgress
            selectedStatus == MediaListStatus.COMPLETED && totalProgress != null -> totalProgress
            selectedStatus == MediaListStatus.PLANNING -> 0
            else -> currentProgress
        }
        mutableStateOf(initialProgress)
    }

    var progressVolumes by remember(currentProgressVolumes, selectedStatus, totalVolumes) {
        val initialVolumes = when {
            currentProgressVolumes != null && currentProgressVolumes > 0 -> currentProgressVolumes
            selectedStatus == MediaListStatus.COMPLETED && totalVolumes != null -> totalVolumes
            selectedStatus == MediaListStatus.PLANNING -> 0
            else -> currentProgressVolumes ?: 0
        }
        mutableStateOf(initialVolumes)
    }

    var score by remember(currentScore) { mutableStateOf(currentScore) }
    var rewatches by remember(currentRewatches) { mutableStateOf(currentRewatches) }
    var priority by remember(currentPriority) { mutableStateOf(currentPriority) }

    var isInitialLoad by remember { mutableStateOf(true) }
    var previousStatus by remember { mutableStateOf(selectedStatus) }

    val isPlanToWatch = selectedStatus == MediaListStatus.PLANNING

    LaunchedEffect(selectedStatus) {
        if (isInitialLoad) {
            isInitialLoad = false
            previousStatus = selectedStatus
            return@LaunchedEffect
        }

        val (newProgress, shouldIncrementRewatches) = MediaListValidator.calculateStatusChangeAdjustments(
            previousStatus = previousStatus,
            newStatus = selectedStatus,
            currentProgress = progress,
            totalProgress = totalProgress
        )

        progress = newProgress
        if (shouldIncrementRewatches) {
            rewatches++
        }

        previousStatus = selectedStatus
    }

    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BottomSheetDefaults.DragHandle()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = responsive.horizontalPadding)
                .padding(bottom = responsive.xlargePadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
                ) {
                    Text(
                        text = stringResource(Res.string.list_edit_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mediaTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
            ) {
                Text(
                    text = stringResource(Res.string.list_status),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    getStatusOptions(mediaType, mediaStatus).forEach { status ->
                        val isEnabled = isStatusEnabled(status, mediaStatus)
                        ExpressiveFilterChip(
                            selected = selectedStatus == status,
                            onClick = { if (isEnabled) selectedStatus = status },
                            label = {
                                Text(getStatusLabel(status, isAnime))
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = getStatusIcon(status),
                                    contentDescription = null,
                                    modifier = Modifier.size(responsive.smallIconSize)
                                )
                            },
                            enabled = isEnabled
                        )
                    }
                }
            }

            if (shouldShowPriority(selectedStatus)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    Text(
                        text = stringResource(Res.string.list_priority),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                        verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                    ) {
                        MediaListPriority.entries.forEach { priorityOption ->
                            ExpressiveFilterChip(
                                selected = priority == priorityOption,
                                onClick = { priority = priorityOption },
                                label = {
                                    Text(getPriorityLabel(priorityOption))
                                }
                            )
                        }
                    }
                }
            }

            if (shouldShowProgress(selectedStatus)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    Text(
                        text = stringResource(
                            if (isAnime) Res.string.list_episodes_watched
                            else Res.string.list_chapters_read
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = {
                                if (progress > 0) {
                                    progress--
                                    haptics.tick()
                                }
                            },
                            enabled = selectedStatus != MediaListStatus.COMPLETED && progress > 0,
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Minus,
                                contentDescription = stringResource(Res.string.list_decrease),
                                modifier = Modifier.size(responsive.smallIconSize)
                            )
                        }

                        Spacer(modifier = Modifier.width(responsive.largePadding))

                        ProgressNumberField(
                            value = progress,
                            max = maxProgress,
                            onValueChange = { progress = it },
                            unit = if (isAnime) {
                                stringResource(Res.string.episodes_suffix)
                            } else {
                                stringResource(Res.string.chapters_short).lowercase()
                            },
                            total = totalProgress,
                            accessibilityLabel = stringResource(
                                if (isAnime) Res.string.list_episodes_watched else Res.string.list_chapters_read
                            ),
                            enabled = selectedStatus != MediaListStatus.COMPLETED,
                            onValidityChange = { isProgressInputValid = it }
                        )

                        Spacer(modifier = Modifier.width(responsive.largePadding))

                        FilledIconButton(
                            onClick = {
                                if (progress < maxProgress) {
                                    progress++
                                    haptics.tick()
                                }
                            },
                            enabled = selectedStatus != MediaListStatus.COMPLETED && progress < maxProgress,
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Plus,
                                contentDescription = stringResource(Res.string.list_increase),
                                modifier = Modifier.size(responsive.smallIconSize)
                            )
                        }
                    }

                    if (totalProgress != null && totalProgress > 0) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
                        ) {
                            ExpressiveLinearProgress(
                                progress = { progress.toFloat() / totalProgress.toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                thickness = responsive.smallSpacing
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val percentage = ((progress.toFloat() / totalProgress.toFloat()) * 100).toInt().coerceIn(0, 100)
                                Text(
                                    text = "$percentage%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!isAnime && shouldShowProgress(selectedStatus)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    Text(
                        text = stringResource(Res.string.list_volumes_read),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = {
                                if (progressVolumes > 0) {
                                    progressVolumes--
                                    haptics.tick()
                                }
                            },
                            enabled = selectedStatus != MediaListStatus.COMPLETED && progressVolumes > 0,
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Minus,
                                contentDescription = stringResource(Res.string.list_decrease),
                                modifier = Modifier.size(responsive.smallIconSize)
                            )
                        }

                        Spacer(modifier = Modifier.width(responsive.largePadding))

                        ProgressNumberField(
                            value = progressVolumes,
                            max = maxVolumes,
                            onValueChange = { progressVolumes = it },
                            unit = stringResource(Res.string.volumes_short).lowercase(),
                            total = totalVolumes,
                            accessibilityLabel = stringResource(Res.string.list_volumes_read),
                            enabled = selectedStatus != MediaListStatus.COMPLETED,
                            onValidityChange = { isVolumesInputValid = it }
                        )

                        Spacer(modifier = Modifier.width(responsive.largePadding))

                        FilledIconButton(
                            onClick = {
                                if (progressVolumes < maxVolumes) {
                                    progressVolumes++
                                    haptics.tick()
                                }
                            },
                            enabled = selectedStatus != MediaListStatus.COMPLETED && progressVolumes < maxVolumes,
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Plus,
                                contentDescription = stringResource(Res.string.list_increase),
                                modifier = Modifier.size(responsive.smallIconSize)
                            )
                        }
                    }

                    if (totalVolumes != null && totalVolumes > 0) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
                        ) {
                            ExpressiveLinearProgress(
                                progress = { progressVolumes.toFloat() / totalVolumes.toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                thickness = responsive.smallSpacing
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                val percentage = ((progressVolumes.toFloat() / totalVolumes.toFloat()) * 100).toInt()
                                Text(
                                    text = "$percentage%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (shouldShowScore(selectedStatus)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(Res.string.list_your_score),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = score?.takeIf { it > 0f }?.let { scoreValue ->
                                val rounded = (scoreValue * 10).toInt() / 10.0
                                rounded.toString()
                            } ?: stringResource(Res.string.list_not_scored),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(10) { index ->
                            val starValue = index + 1
                            val isFilled = (score ?: 0f) >= starValue
                            Icon(
                                imageVector = if (isFilled) TablerIcons.Filled.Star else TablerIcons.Outlined.Star,
                                contentDescription = null,
                                modifier = Modifier.size(responsive.smallIconSize),
                                tint = if (isFilled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                }
                            )
                            if (index < 9) {
                                Spacer(modifier = Modifier.width(responsive.smallPadding))
                            }
                        }
                    }

                    Slider(
                        value = score ?: 0f,
                        onValueChange = { value ->
                            val roundedValue = (value * 2).toInt() / 2f
                            score = if (roundedValue == 0f) null else roundedValue
                        },
                        valueRange = 0f..10f,
                        steps = 19,
                        modifier = Modifier.padding(horizontal = responsive.horizontalPadding).fillMaxWidth()
                    )
                }
            }

            if (shouldShowRewatches(selectedStatus)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    Text(
                        text = stringResource(Res.string.list_rewatches),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledIconButton(
                            onClick = {
                                if (rewatches > 0) {
                                    rewatches--
                                    haptics.tick()
                                }
                            },
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Minus,
                                contentDescription = stringResource(Res.string.list_decrease)
                            )
                        }

                        Spacer(modifier = Modifier.width(responsive.xlargePadding))

                        Text(
                            text = rewatches.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.width(responsive.xlargePadding))

                        FilledIconButton(
                            onClick = {
                                rewatches++
                                haptics.tick()
                            },
                            modifier = Modifier.size(responsive.minTouchTarget),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Plus,
                                contentDescription = stringResource(Res.string.list_increase)
                            )
                        }
                    }
                }
            }

            if (onDelete != null) {
                TextButton(
                    onClick = {
                        onDelete()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = TablerIcons.Outlined.Trash,
                        contentDescription = null,
                        modifier = Modifier.size(responsive.smallIconSize)
                    )
                    Spacer(modifier = Modifier.width(responsive.smallSpacing))
                    Text(
                        text = stringResource(Res.string.detail_delete_tooltip),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = SmoothCornerShape(responsive.xlargePadding)
                    ) {
                        Text(
                            text = stringResource(Res.string.list_cancel),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Button(
                        onClick = {
                            haptics.confirm()
                            onSave(
                                selectedStatus,
                                progress,
                                if (!isAnime && progressVolumes > 0) progressVolumes else null,
                                score,
                                currentNote,
                                currentStartDate,
                                rewatches,
                                priority
                            )
                            onDismiss()
                        },
                        enabled = !shouldShowProgress(selectedStatus) ||
                            (isProgressInputValid && (isAnime || isVolumesInputValid)),
                        modifier = Modifier.weight(1f),
                        shape = SmoothCornerShape(responsive.xlargePadding),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = stringResource(Res.string.list_save),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                                                                                                          }
            }
        }
    }

