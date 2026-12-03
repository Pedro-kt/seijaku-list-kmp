package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

private const val SHIMMER_DURATION_MS = 1200

@Composable
fun ShimmerPlaceholder(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape
) {
    val baseColor = MaterialTheme.colorScheme.surfaceVariant
    val colors = listOf(
        baseColor.copy(alpha = 0.4f),
        baseColor.copy(alpha = 0.8f),
        baseColor.copy(alpha = 0.4f)
    )
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(SHIMMER_DURATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                val width = size.width
                val start = -width + progress * 2 * width
                drawRect(
                    brush = Brush.linearGradient(
                        colors = colors,
                        start = Offset(start, 0f),
                        end = Offset(start + width, size.height)
                    )
                )
            }
    )
}
