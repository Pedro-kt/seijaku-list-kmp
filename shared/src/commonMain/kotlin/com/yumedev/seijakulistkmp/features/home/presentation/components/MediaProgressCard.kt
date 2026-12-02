package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ExpressiveMotion
import com.yumedev.seijakulistkmp.ui.theme.MotionTokens
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Plus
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

@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    onUpdateProgress: (Int) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
        animationSpec = ExpressiveMotion.quickSpring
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
            MediaCover(
                imageUrl = info?.coverImage,
                fadeColor = containerColor,
                modifier = Modifier
                    .weight(CoverWeight)
                    .fillMaxHeight()
            )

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

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (total != null) {
            val fraction by animateFloatAsState(
                targetValue = (progress.toFloat() / total).coerceIn(0f, 1f),
                animationSpec = ExpressiveMotion.standardEase
            )

            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .weight(1f)
                    .height(ProgressTrackHeight),
                color = colorScheme.primary,
                trackColor = colorScheme.surfaceContainerHighest
            )
        } else {
            ReleaseStatus(
                label = statusLabel,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedContent(
            targetState = progress,
            transitionSpec = { rollTransition() }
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
    val iconRotation by animateFloatAsState(
        targetValue = progress * QuarterTurnDegrees,
        animationSpec = ExpressiveMotion.quickSpring
    )

    FilledTonalButton(
        onClick = onClick,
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
    AnimatedContent(
        targetState = nextValue,
        modifier = Modifier
            .weight(1f, fill = false)
            .clearAndSetSemantics { },
        transitionSpec = { rollTransition() }
    ) { value ->
        Text(
            text = shortProgressLabel(mediaType, value),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun AnimatedContentTransitionScope<Int>.rollTransition(): ContentTransform {
    val direction = if (targetState >= initialState) 1 else -1
    val duration = MotionTokens.DURATION_MEDIUM

    return (slideInVertically(tween(duration)) { it * direction } + fadeIn(tween(duration)))
        .togetherWith(
            slideOutVertically(tween(duration)) { -it * direction } + fadeOut(tween(duration))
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
