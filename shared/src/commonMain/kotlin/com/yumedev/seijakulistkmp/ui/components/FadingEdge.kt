package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object FadingEdgeDefaults {
    val Height = 32.dp
}

fun Modifier.topFadingEdge(
    height: Dp = FadingEdgeDefaults.Height,
    strength: () -> Float,
): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val edge = strength().coerceIn(0f, 1f)
        val heightPx = height.toPx().coerceAtMost(size.height)
        if (edge > 0f && heightPx > 0f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 1f - edge),
                    1f to Color.Black,
                    startY = 0f,
                    endY = heightPx
                ),
                size = Size(size.width, heightPx),
                blendMode = BlendMode.DstIn
            )
        }
    }
