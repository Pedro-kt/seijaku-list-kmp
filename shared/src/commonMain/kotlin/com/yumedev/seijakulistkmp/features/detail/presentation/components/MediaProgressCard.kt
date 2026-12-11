package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressAction
import com.yumedev.seijakulistkmp.features.tracking.domain.validator.MediaListValidator
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusColor
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusIcon
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Edit
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.Pencil
import dev.seyfarth.tablericons.outlined.PlayerSkipForward
import dev.seyfarth.tablericons.outlined.PlayerPlay
import dev.seyfarth.tablericons.outlined.Plus
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*

private val StatusDotSize = 8.dp
private const val DISABLED_ALPHA = 0.38f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    mediaStatus: String?,
    totalEpisodes: Int?,
    totalChapters: Int?,
    temporaryProgress: Int?,
    latestReleased: Int?,
    onProgressAction: () -> Unit,
    onDecrementProgress: () -> Unit,
    onStatusSelected: (MediaListStatus) -> Unit,
    onEditClick: () -> Unit,
    onWriteProgress: () -> Unit,
    onCatchUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    val total = when (mediaType) {
        MediaType.ANIME -> totalEpisodes
        MediaType.MANGA -> totalChapters
    }
    val displayProgress = temporaryProgress ?: entry.progress

    val progressAction = MediaListValidator.getProgressAction(
        currentStatus = entry.status,
        currentProgress = displayProgress,
        total = total,
        mediaStatus = mediaStatus,
        latestReleased = latestReleased
    )
    val canDecrement = MediaListValidator.canDecrementProgress(entry.status, displayProgress)
    val canWriteProgress = MediaListValidator.canJumpProgress(entry.status)
    val catchUpTarget = latestReleased?.takeIf {
        mediaType == MediaType.ANIME && canWriteProgress && it > displayProgress
    }

    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = motion.defaultSpatialSpec()
        ) + fadeIn(animationSpec = motion.defaultEffectsSpec()),
        exit = slideOutVertically(
            targetOffsetY = { it / 2 },
            animationSpec = motion.defaultSpatialSpec()
        ) + fadeOut(animationSpec = motion.fastEffectsSpec()),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
        ) {
            AnimatedVisibility(
                visible = catchUpTarget != null,
                enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) +
                    fadeIn(animationSpec = motion.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = motion.fastSpatialSpec()) +
                    fadeOut(animationSpec = motion.fastEffectsSpec())
            ) {
                val target = catchUpTarget ?: 0
                AssistChip(
                    onClick = onCatchUp,
                    label = { Text(stringResource(Res.string.catch_up_chip, target)) },
                    leadingIcon = {
                        Icon(
                            imageVector = TablerIcons.Outlined.PlayerSkipForward,
                            contentDescription = null,
                            modifier = Modifier.size(AssistChipDefaults.IconSize)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        leadingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    border = null
                )
            }
            HorizontalFloatingToolbar(
                expanded = true,
                floatingActionButton = {
                    ProgressActionButton(
                        action = progressAction,
                        onClick = onProgressAction
                    )
                },
                modifier = Modifier.wrapContentWidth(),
                shape = RoundedCornerShape(50),
                colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                    toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                contentPadding = PaddingValues(
                    horizontal = responsive.mediumPadding,
                    vertical = responsive.smallPadding
                )
            ) {
                ProgressControlsGroup(
                    status = entry.status,
                    mediaType = mediaType,
                    mediaStatus = mediaStatus,
                    displayProgress = displayProgress,
                    total = total,
                    canDecrement = canDecrement,
                    canWriteProgress = canWriteProgress,
                    onDecrementProgress = onDecrementProgress,
                    onStatusSelected = onStatusSelected,
                    onWriteProgress = onWriteProgress,
                    onEditClick = onEditClick,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProgressActionButton(
    action: ProgressAction,
    onClick: () -> Unit
) {
    val isEnabled = action != ProgressAction.NONE
    val icon: ImageVector = when (action) {
        ProgressAction.START -> TablerIcons.Outlined.PlayerPlay
        ProgressAction.COMPLETE -> TablerIcons.Outlined.Check
        ProgressAction.INCREMENT, ProgressAction.NONE -> TablerIcons.Outlined.Plus
    }
    val description = when (action) {
        ProgressAction.START -> stringResource(Res.string.list_action_start)
        ProgressAction.COMPLETE -> stringResource(Res.string.list_action_complete)
        ProgressAction.INCREMENT, ProgressAction.NONE -> stringResource(Res.string.list_increase)
    }

    val haptics = LocalAppHaptics.current

    FloatingToolbarDefaults.VibrantFloatingActionButton(
        onClick = {
            if (isEnabled) {
                haptics.confirm()
                onClick()
            }
        },
        modifier = Modifier.semantics { if (!isEnabled) disabled() },
        containerColor = if (isEnabled) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        contentColor = if (isEnabled) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        }
    ) {
        Crossfade(
            targetState = icon,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()
        ) { currentIcon ->
            Icon(
                imageVector = currentIcon,
                contentDescription = description
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProgressControlsGroup(
    status: MediaListStatus,
    mediaType: MediaType,
    mediaStatus: String?,
    displayProgress: Int,
    total: Int?,
    canDecrement: Boolean,
    canWriteProgress: Boolean,
    onDecrementProgress: () -> Unit,
    onStatusSelected: (MediaListStatus) -> Unit,
    onWriteProgress: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalAppHaptics.current
    val decrementInteraction = remember { MutableInteractionSource() }
    val statusInteraction = remember { MutableInteractionSource() }
    val editInteraction = remember { MutableInteractionSource() }
    val decreaseLabel = stringResource(Res.string.list_decrease)
    val editLabel = stringResource(Res.string.list_edit_title)
    val availableStatuses = remember(mediaStatus, mediaType, status) {
        val statuses = MediaListValidator.getAvailableStatuses(mediaStatus, mediaType)
        if (status in statuses) statuses else listOf(status) + statuses
    }
    val writeProgressLabel = stringResource(
        when (mediaType) {
            MediaType.ANIME -> Res.string.progress_input_title_episode
            MediaType.MANGA -> Res.string.progress_input_title_chapter
        }
    )

    ButtonGroup(
        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState) },
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        customItem(
            buttonGroupContent = {
                FilledTonalIconButton(
                    onClick = {
                        haptics.tick()
                        onDecrementProgress()
                    },
                    enabled = canDecrement,
                    interactionSource = decrementInteraction,
                    modifier = Modifier.animateWidth(decrementInteraction)
                ) {
                    Icon(
                        imageVector = TablerIcons.Outlined.Minus,
                        contentDescription = decreaseLabel
                    )
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    text = { Text(decreaseLabel) },
                    enabled = canDecrement,
                    onClick = {
                        menuState.dismiss()
                        haptics.tick()
                        onDecrementProgress()
                    },
                    leadingIcon = { Icon(TablerIcons.Outlined.Minus, contentDescription = null) }
                )
            }
        )
        customItem(
            buttonGroupContent = {
                ProgressStatusSelector(
                    status = status,
                    mediaType = mediaType,
                    mediaStatus = mediaStatus,
                    displayProgress = displayProgress,
                    total = total,
                    canWriteProgress = canWriteProgress,
                    onStatusSelected = onStatusSelected,
                    onWriteProgress = onWriteProgress,
                    interactionSource = statusInteraction,
                    modifier = Modifier.animateWidth(statusInteraction)
                )
            },
            menuContent = { menuState ->
                if (canWriteProgress) {
                    DropdownMenuItem(
                        text = { Text(writeProgressLabel) },
                        onClick = {
                            menuState.dismiss()
                            onWriteProgress()
                        },
                        leadingIcon = { Icon(TablerIcons.Outlined.Pencil, contentDescription = null) }
                    )
                }
                availableStatuses.forEach { option ->
                    val isSelected = option == status
                    DropdownMenuItem(
                        text = { Text(option.statusLabel(mediaType)) },
                        enabled = isSelected || MediaListValidator.isStatusAllowed(option, mediaStatus),
                        onClick = {
                            menuState.dismiss()
                            if (!isSelected) {
                                haptics.confirm()
                                onStatusSelected(option)
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = option.statusIcon(),
                                contentDescription = null,
                                tint = option.statusColor()
                            )
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(TablerIcons.Outlined.Check, contentDescription = null)
                            }
                        }
                    )
                }
            }
        )
        customItem(
            buttonGroupContent = {
                IconButton(
                    onClick = {
                        haptics.tick()
                        onEditClick()
                    },
                    interactionSource = editInteraction,
                    modifier = Modifier.animateWidth(editInteraction)
                ) {
                    Icon(
                        imageVector = TablerIcons.Outlined.Edit,
                        contentDescription = editLabel,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            menuContent = { menuState ->
                DropdownMenuItem(
                    text = { Text(editLabel) },
                    onClick = {
                        menuState.dismiss()
                        haptics.tick()
                        onEditClick()
                    },
                    leadingIcon = { Icon(TablerIcons.Outlined.Edit, contentDescription = null) }
                )
            }
        )
    }
}

@Composable
private fun ProgressStatusSelector(
    status: MediaListStatus,
    mediaType: MediaType,
    mediaStatus: String?,
    displayProgress: Int,
    total: Int?,
    canWriteProgress: Boolean,
    onStatusSelected: (MediaListStatus) -> Unit,
    onWriteProgress: () -> Unit,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    var showStatusMenu by remember { mutableStateOf(false) }

    val progressText = total?.let { "$displayProgress/$it" } ?: "$displayProgress"
    val unitText = when (mediaType) {
        MediaType.ANIME -> stringResource(Res.string.episodes_suffix)
        MediaType.MANGA -> stringResource(Res.string.chapters_short).lowercase()
    }
    val statusText = status.statusLabel(mediaType)
    val changeStatusLabel = stringResource(Res.string.list_change_status)

    val availableStatuses = remember(mediaStatus, mediaType, status) {
        val statuses = MediaListValidator.getAvailableStatuses(mediaStatus, mediaType)
        if (status in statuses) statuses else listOf(status) + statuses
    }

    Box(modifier = modifier) {
        Surface(
            onClick = {
                haptics.tick()
                showStatusMenu = true
            },
            shape = RoundedCornerShape(50),
            color = Color.Transparent,
            interactionSource = interactionSource,
            modifier = Modifier.semantics {
                contentDescription = "$progressText $unitText, $statusText. $changeStatusLabel"
            }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(
                    horizontal = responsive.mediumPadding,
                    vertical = responsive.smallPadding
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
                ) {
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                    Text(
                        text = unitText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline()
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(StatusDotSize)
                            .background(status.statusColor(), CircleShape)
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        DropdownMenu(
            expanded = showStatusMenu,
            onDismissRequest = { showStatusMenu = false }
        ) {
            if (canWriteProgress) {
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(
                                when (mediaType) {
                                    MediaType.ANIME -> Res.string.progress_input_title_episode
                                    MediaType.MANGA -> Res.string.progress_input_title_chapter
                                }
                            )
                        )
                    },
                    onClick = {
                        showStatusMenu = false
                        onWriteProgress()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = TablerIcons.Outlined.Pencil,
                            contentDescription = null
                        )
                    }
                )
                HorizontalDivider()
            }
            availableStatuses.forEach { option ->
                val isSelected = option == status
                DropdownMenuItem(
                    text = { Text(option.statusLabel(mediaType)) },
                    onClick = {
                        showStatusMenu = false
                        if (!isSelected) {
                            haptics.confirm()
                            onStatusSelected(option)
                        }
                    },
                    enabled = isSelected || MediaListValidator.isStatusAllowed(option, mediaStatus),
                    leadingIcon = {
                        Icon(
                            imageVector = option.statusIcon(),
                            contentDescription = null,
                            tint = option.statusColor()
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Check,
                                contentDescription = null
                            )
                        }
                    }
                )
            }
        }
    }
}
