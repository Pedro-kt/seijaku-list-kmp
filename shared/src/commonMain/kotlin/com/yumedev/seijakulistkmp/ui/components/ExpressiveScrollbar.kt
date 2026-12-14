package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.theme.SmoothShapes
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

private val ThumbIdleWidth = 6.dp
private val ThumbActiveWidth = 24.dp
private val ThumbHeight = 48.dp
private val TouchTargetSize = 48.dp
private val EdgePadding = 4.dp
private val LabelGap = 12.dp

private class ScrollbarMetrics(
    val canScroll: Boolean,
    val progress: Float,
    val totalLines: Int,
    val visibleLines: Float,
    val itemsPerLine: Int,
    val totalItems: Int,
)

private val NoScroll = ScrollbarMetrics(false, 0f, 0, 0f, 1, 0)

private fun metrics(
    totalItems: Int,
    itemsPerLine: Int,
    firstLine: Int,
    firstLineOffsetFraction: Float,
    visibleLines: Float,
    canScroll: Boolean,
): ScrollbarMetrics {
    if (!canScroll || totalItems == 0) return NoScroll
    val perLine = itemsPerLine.coerceAtLeast(1)
    val totalLines = ceil(totalItems / perLine.toFloat()).toInt()
    val scrollableLines = (totalLines - visibleLines).coerceAtLeast(1f)
    val progress = ((firstLine + firstLineOffsetFraction) / scrollableLines).coerceIn(0f, 1f)
    return ScrollbarMetrics(true, progress, totalLines, visibleLines, perLine, totalItems)
}

@Composable
fun ExpressiveScrollbar(
    state: LazyListState,
    modifier: Modifier = Modifier,
    labelFor: ((index: Int) -> String?)? = null,
) {
    val scrollMetrics by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf NoScroll
            val first = visible.first()
            val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
            val averageSize = visible.sumOf { it.size }.toFloat() / visible.size + info.mainAxisItemSpacing
            metrics(
                totalItems = info.totalItemsCount,
                itemsPerLine = 1,
                firstLine = state.firstVisibleItemIndex,
                firstLineOffsetFraction = state.firstVisibleItemScrollOffset / first.size.coerceAtLeast(1).toFloat(),
                visibleLines = viewport / averageSize.coerceAtLeast(1f),
                canScroll = state.canScrollForward || state.canScrollBackward
            )
        }
    }
    ScrollbarLayout(
        metrics = scrollMetrics,
        isScrolling = state.isScrollInProgress,
        scrollToItem = { state.scrollToItem(it) },
        labelFor = labelFor,
        modifier = modifier
    )
}

@Composable
fun ExpressiveScrollbar(
    state: LazyGridState,
    modifier: Modifier = Modifier,
    labelFor: ((index: Int) -> String?)? = null,
) {
    val scrollMetrics by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val visible = info.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf NoScroll
            val first = visible.first()
            val columns = (visible.maxOf { it.column } + 1).coerceAtLeast(1)
            val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
            val rows = visible.groupBy { it.row }.values
            val averageRow = rows.sumOf { row -> row.maxOf { it.size.height } }.toFloat() / rows.size + info.mainAxisItemSpacing
            metrics(
                totalItems = info.totalItemsCount,
                itemsPerLine = columns,
                firstLine = state.firstVisibleItemIndex / columns,
                firstLineOffsetFraction = state.firstVisibleItemScrollOffset / first.size.height.coerceAtLeast(1).toFloat(),
                visibleLines = viewport / averageRow.coerceAtLeast(1f),
                canScroll = state.canScrollForward || state.canScrollBackward
            )
        }
    }
    ScrollbarLayout(
        metrics = scrollMetrics,
        isScrolling = state.isScrollInProgress,
        scrollToItem = { state.scrollToItem(it) },
        labelFor = labelFor,
        modifier = modifier
    )
}

@Composable
private fun ScrollbarLayout(
    metrics: ScrollbarMetrics,
    isScrolling: Boolean,
    scrollToItem: suspend (Int) -> Unit,
    labelFor: ((Int) -> String?)?,
    modifier: Modifier,
) {
    if (!metrics.canScroll) return

    val motion = MaterialTheme.motionScheme
    val haptics by rememberUpdatedState(LocalAppHaptics.current)
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentMetrics by rememberUpdatedState(metrics)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var targetIndex by remember { mutableIntStateOf(0) }
    var lastLabel by remember { mutableStateOf("") }
    var scrollJob by remember { mutableStateOf<Job?>(null) }

    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) ThumbActiveWidth else ThumbIdleWidth,
        animationSpec = motion.fastSpatialSpec(),
        label = "scrollbarThumbWidth"
    )
    val thumbAlpha by animateFloatAsState(
        targetValue = if (isDragging || isScrolling) 1f else 0.6f,
        animationSpec = motion.defaultEffectsSpec(),
        label = "scrollbarThumbAlpha"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val trackHeightPx = constraints.maxHeight.toFloat()
        val thumbHeightPx = with(density) { ThumbHeight.toPx() }
        val travelPx = (trackHeightPx - thumbHeightPx).coerceAtLeast(0f)
        val fraction = if (isDragging) dragFraction else metrics.progress
        val thumbTopPx = (fraction * travelPx).roundToInt()

        fun indexForFraction(value: Float): Int {
            val current = currentMetrics
            val scrollableLines = (current.totalLines - current.visibleLines).coerceAtLeast(0f)
            val line = (value * scrollableLines).roundToInt()
            return (line * current.itemsPerLine).coerceIn(0, (current.totalItems - 1).coerceAtLeast(0))
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(0, thumbTopPx) }
                .padding(end = EdgePadding)
                .size(width = TouchTargetSize, height = TouchTargetSize.coerceAtLeast(ThumbHeight))
                .semantics { hideFromAccessibility() }
                .pointerInput(travelPx) {
                    var startFraction = 0f
                    var accumulated = 0f
                    detectVerticalDragGestures(
                        onDragStart = {
                            startFraction = currentMetrics.progress
                            accumulated = 0f
                            dragFraction = startFraction
                            targetIndex = indexForFraction(startFraction)
                            isDragging = true
                            haptics.tick()
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            accumulated += dragAmount
                            val next = if (travelPx > 0f) {
                                (startFraction + accumulated / travelPx).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            dragFraction = next
                            val index = indexForFraction(next)
                            if (index != targetIndex) {
                                targetIndex = index
                                scrollJob?.cancel()
                                scrollJob = scope.launch { scrollToItem(index) }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            Box(
                modifier = Modifier
                    .width(thumbWidth)
                    .height(ThumbHeight)
                    .graphicsLayer { alpha = thumbAlpha }
                    .background(
                        color = if (isDragging) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        shape = SmoothShapes.corner8
                    )
            )
        }

        val label = if (isDragging) labelFor?.invoke(targetIndex) else null
        SideEffect { if (label != null) lastLabel = label }
        AnimatedVisibility(
            visible = label != null,
            enter = fadeIn(motion.fastEffectsSpec()) + scaleIn(
                animationSpec = motion.fastSpatialSpec(),
                initialScale = 0.8f,
                transformOrigin = TransformOrigin(1f, 0.5f)
            ),
            exit = fadeOut(motion.fastEffectsSpec()) + scaleOut(
                animationSpec = motion.fastSpatialSpec(),
                targetScale = 0.8f,
                transformOrigin = TransformOrigin(1f, 0.5f)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset {
                    IntOffset(
                        x = -(TouchTargetSize + EdgePadding + LabelGap).roundToPx(),
                        y = thumbTopPx
                    )
                }
        ) {
            Surface(
                shape = SmoothShapes.corner16,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = 2.dp,
                modifier = Modifier.height(ThumbHeight)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label ?: lastLabel,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
