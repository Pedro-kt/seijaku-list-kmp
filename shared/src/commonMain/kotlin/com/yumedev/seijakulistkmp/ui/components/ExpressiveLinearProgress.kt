package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion

private val WaveRoom = 6.dp

internal fun wavyAmplitude(progress: Float, reduceMotion: Boolean): Float =
    if (reduceMotion || progress.isNaN() || progress <= 0f || progress >= 1f) 0f else 1f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLinearProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    thickness: Dp = 4.dp,
    animated: Boolean = true,
) {
    val reduceMotion = LocalReduceMotion.current
    val density = LocalDensity.current
    val stroke = remember(density, thickness) {
        Stroke(width = with(density) { thickness.toPx() }, cap = StrokeCap.Round)
    }
    val amplitude = remember(reduceMotion) {
        { value: Float -> wavyAmplitude(value, reduceMotion) }
    }

    LinearWavyProgressIndicator(
        progress = { progress().coerceIn(0f, 1f) },
        modifier = modifier.height(if (reduceMotion) thickness else thickness + WaveRoom),
        color = color,
        trackColor = trackColor,
        stroke = stroke,
        trackStroke = stroke,
        amplitude = amplitude,
        waveSpeed = if (animated) WavyProgressIndicatorDefaults.LinearDeterminateWavelength else 0.dp,
    )
}
