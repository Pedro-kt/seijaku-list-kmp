package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

private val NextCardPeek = 32.dp
private val ColumnTargetWidth = 280.dp

@Composable
internal fun MediaProgressSection(
    title: String,
    list: List<MediaListEntry>,
    mediaType: MediaType,
    onUpdateProgress: (Int, Int) -> Unit,
    onMediaClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    nextAiringByMediaId: Map<Int, NextAiring> = emptyMap(),
    currentTime: () -> Long = { 0L }
) {
    if (list.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val listState = rememberLazyListState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = responsive.horizontalPadding)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cardWidth = remember(maxWidth, responsive) {
                mediaProgressCardWidth(
                    viewportWidth = maxWidth,
                    horizontalPadding = responsive.horizontalPadding,
                    spacing = responsive.spacingBetweenCards
                )
            }

            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(responsive.spacingBetweenCards),
                flingBehavior = rememberSnapFlingBehavior(
                    lazyListState = listState,
                    snapPosition = SnapPosition.Start
                )
            ) {
                items(
                    items = list,
                    key = { it.mediaId }
                ) { entry ->
                    MediaProgressCard(
                        entry = entry,
                        mediaType = mediaType,
                        onUpdateProgress = { newProgress ->
                            onUpdateProgress(entry.mediaId, newProgress)
                        },
                        onClick = { onMediaClick(entry.mediaId) },
                        nextAiring = nextAiringByMediaId[entry.mediaId],
                        currentTime = currentTime,
                        modifier = Modifier
                            .animateItem(
                                fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec()
                            )
                            .width(cardWidth)
                    )
                }
            }
        }
    }
}

internal fun mediaProgressCardWidth(
    viewportWidth: Dp,
    horizontalPadding: Dp,
    spacing: Dp
): Dp {
    val usableWidth = (viewportWidth - horizontalPadding * 2 - NextCardPeek).coerceAtLeast(0.dp)
    val columns = ((usableWidth + spacing) / (ColumnTargetWidth + spacing)).toInt().coerceAtLeast(1)
    val columnWidth = (usableWidth + spacing) / columns - spacing

    return columnWidth.coerceIn(
        MediaProgressCardDefaults.MinWidth,
        MediaProgressCardDefaults.MaxWidth
    )
}
