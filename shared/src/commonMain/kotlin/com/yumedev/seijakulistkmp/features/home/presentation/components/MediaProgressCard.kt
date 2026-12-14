package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.domain.model.CountdownUnit
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiringCountdown
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.components.ExpressiveLinearProgress
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.Plus
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.chapter_short_number
import seijakulistkmp.shared.generated.resources.episode_short_number
import seijakulistkmp.shared.generated.resources.format_light_novel
import seijakulistkmp.shared.generated.resources.format_manga
import seijakulistkmp.shared.generated.resources.format_movie
import seijakulistkmp.shared.generated.resources.format_music
import seijakulistkmp.shared.generated.resources.format_ona
import seijakulistkmp.shared.generated.resources.format_one_shot
import seijakulistkmp.shared.generated.resources.format_ova
import seijakulistkmp.shared.generated.resources.format_special
import seijakulistkmp.shared.generated.resources.format_tv
import seijakulistkmp.shared.generated.resources.format_tv_short
import seijakulistkmp.shared.generated.resources.mark_chapter_read
import seijakulistkmp.shared.generated.resources.mark_episode_watched
import seijakulistkmp.shared.generated.resources.next_airing_a11y_days
import seijakulistkmp.shared.generated.resources.next_airing_a11y_hours
import seijakulistkmp.shared.generated.resources.next_airing_a11y_minutes
import seijakulistkmp.shared.generated.resources.next_airing_days
import seijakulistkmp.shared.generated.resources.next_airing_hours
import seijakulistkmp.shared.generated.resources.next_airing_minutes
import seijakulistkmp.shared.generated.resources.status_airing
import seijakulistkmp.shared.generated.resources.status_cancelled
import seijakulistkmp.shared.generated.resources.status_finished
import seijakulistkmp.shared.generated.resources.status_hiatus
import seijakulistkmp.shared.generated.resources.status_not_yet_aired
import seijakulistkmp.shared.generated.resources.status_not_yet_released
import seijakulistkmp.shared.generated.resources.status_publishing

object MediaProgressCardDefaults {
    val MinWidth = 220.dp
    val MaxWidth = 360.dp
}

private const val CoverWeight = 0.32f
private const val ContentWeight = 0.68f
private const val CardPressScale = 0.97f
private const val CoverFadeFraction = 0.5f
private const val QuarterTurnDegrees = 90f
private const val MetadataSeparator = " · "

private val CoverFadeStops = listOf(0f to 0f, 0.4f to 0.2f, 0.75f to 0.7f, 1f to 1f)
private val ContentPadding = PaddingValues(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 8.dp)
private val ActionContentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
private val ProgressTrackHeight = 6.dp
private val StatusDotSize = 6.dp
private val ActionIconSize = 18.dp
private val NextAiringBadgePadding = 6.dp
private val NextAiringIconSize = 12.dp
private const val NextAiringBadgeAlpha = 0.9f

@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    onUpdateProgress: (Int) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nextAiring: NextAiring? = null,
    currentTime: () -> Long = { 0L }
) {
    val info = entry.mediaInfo
    val title = info?.title.orEmpty()
    val total = when (mediaType) {
        MediaType.ANIME -> info?.totalEpisodes
        MediaType.MANGA -> info?.totalChapters
    }?.takeIf { it > 0 }

    val canIncrement = total == null || entry.progress < total
    val nextValue = if (total != null) minOf(entry.progress + 1, total) else entry.progress + 1
    val completesMedia = total != null && nextValue >= total

    val containerColor = MaterialTheme.colorScheme.surfaceContainer
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) CardPressScale else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .widthIn(max = MediaProgressCardDefaults.MaxWidth)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = SeijakuTheme.shapes.cardSymmetric,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .weight(CoverWeight)
                    .fillMaxHeight()
            ) {
                MediaCover(
                    imageUrl = info?.coverImage,
                    fadeColor = containerColor,
                    modifier = Modifier.fillMaxSize()
                )

                if (nextAiring != null) {
                    NextAiringBadge(
                        nextAiring = nextAiring,
                        currentTime = currentTime,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(NextAiringBadgePadding)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(ContentWeight)
                    .padding(ContentPadding)
            ) {
                Text(
                    text = mediaMetadataLine(info),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                ProgressSummary(
                    progress = entry.progress,
                    total = total,
                    statusLabel = mediaStatusLabel(info?.mediaStatus ?: entry.mediaStatus, mediaType),
                    mediaType = mediaType
                )

                Spacer(modifier = Modifier.height(6.dp))

                AdvanceProgressButton(
                    progress = entry.progress,
                    nextValue = nextValue,
                    completesMedia = completesMedia,
                    enabled = canIncrement,
                    mediaType = mediaType,
                    title = title,
                    onClick = { onUpdateProgress(entry.progress + 1) }
                )
            }
        }
    }
}

@Composable
private fun NextAiringBadge(
    nextAiring: NextAiring,
    currentTime: () -> Long,
    modifier: Modifier = Modifier
) {
    val countdown by remember(nextAiring, currentTime) {
        derivedStateOf { NextAiringCountdown.of(nextAiring.airingAt, currentTime()) }
    }
    val value = countdown ?: return

    val label = when (value.unit) {
        CountdownUnit.MINUTES -> stringResource(Res.string.next_airing_minutes, value.value)
        CountdownUnit.HOURS -> stringResource(Res.string.next_airing_hours, value.value)
        CountdownUnit.DAYS -> stringResource(Res.string.next_airing_days, value.value)
    }
    val description = when (value.unit) {
        CountdownUnit.MINUTES -> pluralStringResource(Res.plurals.next_airing_a11y_minutes, value.value, nextAiring.episode, value.value)
        CountdownUnit.HOURS -> pluralStringResource(Res.plurals.next_airing_a11y_hours, value.value, nextAiring.episode, value.value)
        CountdownUnit.DAYS -> pluralStringResource(Res.plurals.next_airing_a11y_days, value.value, nextAiring.episode, value.value)
    }

    Row(
        modifier = modifier
            .clip(SeijakuTheme.shapes.badge)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = NextAiringBadgeAlpha))
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = TablerIcons.Outlined.Clock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(NextAiringIconSize)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun MediaCover(
    imageUrl: String?,
    fadeColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .drawWithCache {
                val isRtl = layoutDirection == LayoutDirection.Rtl
                val fadeWidth = size.width * CoverFadeFraction
                val fade = Brush.horizontalGradient(
                    colorStops = CoverFadeStops
                        .map { (position, alpha) -> position to fadeColor.copy(alpha = alpha) }
                        .toTypedArray(),
                    startX = if (isRtl) fadeWidth else size.width - fadeWidth,
                    endX = if (isRtl) 0f else size.width
                )

                onDrawWithContent {
                    drawContent()
                    drawRect(brush = fade)
                }
            }
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun ProgressSummary(
    progress: Int,
    total: Int?,
    statusLabel: String?,
    mediaType: MediaType,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (total != null) {
            val fraction by animateFloatAsState(
                targetValue = (progress.toFloat() / total).coerceIn(0f, 1f),
                animationSpec = motion.defaultSpatialSpec()
            )

            ExpressiveLinearProgress(
                progress = { fraction },
                modifier = Modifier.weight(1f),
                color = colorScheme.primary,
                trackColor = colorScheme.surfaceContainerHighest,
                thickness = ProgressTrackHeight
            )
        } else {
            ReleaseStatus(
                label = statusLabel,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedContent(
            targetState = progress,
            transitionSpec = { rollTransition(motion) }
        ) { value ->
            Text(
                text = if (total != null) {
                    buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(value.toString())
                        }
                        append(" / ")
                        append(total.toString())
                    }
                } else {
                    AnnotatedString(shortProgressLabel(mediaType, value))
                },
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ReleaseStatus(
    label: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (label != null) {
            Box(
                modifier = Modifier
                    .size(StatusDotSize)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdvanceProgressButton(
    progress: Int,
    nextValue: Int,
    completesMedia: Boolean,
    enabled: Boolean,
    mediaType: MediaType,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actionDescription = stringResource(
        when (mediaType) {
            MediaType.ANIME -> Res.string.mark_episode_watched
            MediaType.MANGA -> Res.string.mark_chapter_read
        },
        nextValue,
        title
    )
    val haptics = LocalAppHaptics.current
    val iconRotation by animateFloatAsState(
        targetValue = progress * QuarterTurnDegrees,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
    )

    FilledTonalButton(
        onClick = {
            if (completesMedia) haptics.confirm() else haptics.tick()
            onClick()
        },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = actionDescription },
        enabled = enabled,
        shape = SeijakuTheme.shapes.buttonSecondary,
        contentPadding = ActionContentPadding
    ) {
        Icon(
            imageVector = if (completesMedia) TablerIcons.Outlined.Check else TablerIcons.Outlined.Plus,
            contentDescription = null,
            modifier = Modifier
                .size(ActionIconSize)
                .graphicsLayer { rotationZ = if (completesMedia) 0f else iconRotation }
        )

        Spacer(modifier = Modifier.width(6.dp))

        NextProgressLabel(
            nextValue = nextValue,
            mediaType = mediaType
        )
    }
}

@Composable
private fun RowScope.NextProgressLabel(
    nextValue: Int,
    mediaType: MediaType
) {
    val motion = MaterialTheme.motionScheme

    AnimatedContent(
        targetState = nextValue,
        modifier = Modifier
            .weight(1f, fill = false)
            .clearAndSetSemantics { },
        transitionSpec = { rollTransition(motion) }
    ) { value ->
        Text(
            text = shortProgressLabel(mediaType, value),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun AnimatedContentTransitionScope<Int>.rollTransition(motion: MotionScheme): ContentTransform {
    val direction = if (targetState >= initialState) 1 else -1

    return (slideInVertically(motion.defaultSpatialSpec()) { it * direction } + fadeIn(motion.defaultEffectsSpec()))
        .togetherWith(
            slideOutVertically(motion.defaultSpatialSpec()) { -it * direction } + fadeOut(motion.defaultEffectsSpec())
        )
}

@Composable
private fun shortProgressLabel(mediaType: MediaType, value: Int): String {
    return stringResource(
        when (mediaType) {
            MediaType.ANIME -> Res.string.episode_short_number
            MediaType.MANGA -> Res.string.chapter_short_number
        },
        value
    )
}

@Composable
private fun mediaMetadataLine(info: CachedMediaInfo?): String {
    val format = mediaFormatLabel(info?.format)
    val startYear = info?.startYear
    val studio = info?.studios?.firstOrNull { it.isNotBlank() }

    return remember(format, startYear, studio) {
        listOfNotNull(format, startYear?.toString(), studio).joinToString(MetadataSeparator)
    }
}

@Composable
private fun mediaFormatLabel(format: String?): String? {
    return when (format?.uppercase()) {
        "TV" -> stringResource(Res.string.format_tv)
        "TV_SHORT" -> stringResource(Res.string.format_tv_short)
        "MOVIE" -> stringResource(Res.string.format_movie)
        "SPECIAL" -> stringResource(Res.string.format_special)
        "OVA" -> stringResource(Res.string.format_ova)
        "ONA" -> stringResource(Res.string.format_ona)
        "MUSIC" -> stringResource(Res.string.format_music)
        "MANGA" -> stringResource(Res.string.format_manga)
        "NOVEL", "LIGHT_NOVEL" -> stringResource(Res.string.format_light_novel)
        "ONE_SHOT" -> stringResource(Res.string.format_one_shot)
        else -> null
    }
}

@Composable
private fun mediaStatusLabel(status: String?, mediaType: MediaType): String? {
    val isManga = mediaType == MediaType.MANGA

    return when (status?.uppercase()) {
        "RELEASING", "PUBLISHING" -> stringResource(
            if (isManga) Res.string.status_publishing else Res.string.status_airing
        )
        "FINISHED" -> stringResource(Res.string.status_finished)
        "NOT_YET_RELEASED" -> stringResource(
            if (isManga) Res.string.status_not_yet_released else Res.string.status_not_yet_aired
        )
        "CANCELLED" -> stringResource(Res.string.status_cancelled)
        "HIATUS" -> stringResource(Res.string.status_hiatus)
        else -> null
    }
}
