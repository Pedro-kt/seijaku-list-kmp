package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaCardBadgeTone
import com.yumedev.seijakulistkmp.features.detail.presentation.model.MediaCardUiModel
import com.yumedev.seijakulistkmp.ui.theme.InteractionAnimations
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape

@Composable
fun DetailMediaCarousel(
    title: String,
    items: List<MediaCardUiModel>,
    onItemClick: (MediaCardUiModel) -> Unit,
    modifier: Modifier = Modifier,
    contentInset: Dp = ResponsiveTheme.values.horizontalPadding
) {
    if (items.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val listState = rememberLazyListState()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(
            title = title,
            modifier = Modifier.padding(horizontal = contentInset)
        )
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
            contentPadding = PaddingValues(horizontal = contentInset),
            flingBehavior = rememberCardSnapFling(listState)
        ) {
            items(items, key = { "${it.type}_${it.id}" }) { item ->
                MediaCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
internal fun rememberCardSnapFling(listState: LazyListState): FlingBehavior =
    rememberSnapFlingBehavior(lazyListState = listState, snapPosition = SnapPosition.Start)

@Composable
internal fun rememberPressScale(interactionSource: InteractionSource): Float {
    val reduceMotion = LocalReduceMotion.current
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) InteractionAnimations.PRESS_SCALE else 1f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec()
    )
    return scale
}

@Composable
private fun MediaCard(
    item: MediaCardUiModel,
    onClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource)

    Surface(
        onClick = {
            haptics.tick()
            onClick()
        },
        shape = SeijakuTheme.shapes.medium,
        color = Color.Transparent,
        interactionSource = interactionSource,
        modifier = Modifier
            .width(responsive.cardWidth)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            Surface(
                shape = SmoothCornerShape(responsive.cornerRadius),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
            ) {
                Box {
                    AsyncImage(
                        model = item.coverImageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    item.badge?.let { badge ->
                        CardBadge(
                            text = badge,
                            tone = item.badgeTone ?: MediaCardBadgeTone.NEUTRAL,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(responsive.smallPadding)
                        )
                    }
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            item.label?.let { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CardBadge(
    text: String,
    tone: MediaCardBadgeTone,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        MediaCardBadgeTone.PRIMARY -> scheme.primaryContainer to scheme.onPrimaryContainer
        MediaCardBadgeTone.SECONDARY -> scheme.secondaryContainer to scheme.onSecondaryContainer
        MediaCardBadgeTone.TERTIARY -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        MediaCardBadgeTone.NEUTRAL -> scheme.surfaceContainerHighest to scheme.onSurface
    }
    Surface(
        shape = SmoothCornerShape(percent = 50),
        color = container,
        contentColor = content,
        shadowElevation = responsive.smallPadding / 2,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = responsive.mediumPadding,
                vertical = responsive.smallPadding
            )
        )
    }
}
