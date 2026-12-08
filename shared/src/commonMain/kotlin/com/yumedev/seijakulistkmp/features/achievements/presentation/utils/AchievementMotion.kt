package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.ui.theme.ExpressiveMotion
import com.yumedev.seijakulistkmp.ui.theme.MotionTokens
import kotlinx.coroutines.delay

const val ACHIEVEMENTS_MAX_STAGGER_INDEX = 6
const val ACHIEVEMENTS_INTRO_DURATION_MS = 700L

private const val PRESSED_SCALE = 0.97f
private const val COUNT_DURATION_MS = 900

private val entranceSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

fun staggerDelay(index: Int): Long =
    index.coerceIn(0, ACHIEVEMENTS_MAX_STAGGER_INDEX) * MotionTokens.STAGGER_DELAY_SHORT

@Composable
fun rememberEntranceProgress(play: Boolean, delayMillis: Long = 0L): Animatable<Float, AnimationVector1D> {
    val reduceMotion = LocalReduceMotion.current
    val progress = remember { Animatable(if (play && !reduceMotion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(delayMillis)
            progress.animateTo(1f, entranceSpring)
        }
    }
    return progress
}

@Composable
fun Modifier.entrance(play: Boolean, delayMillis: Long = 0L, offset: Dp = 24.dp): Modifier {
    val progress = rememberEntranceProgress(play, delayMillis)
    return graphicsLayer {
        val value = progress.value
        alpha = value
        translationY = (1f - value) * offset.toPx()
    }
}

@Composable
fun Modifier.pressScale(interactionSource: InteractionSource): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) PRESSED_SCALE else 1f,
        animationSpec = ExpressiveMotion.quickSpring,
        label = "pressScale"
    )
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

@Composable
fun animatedProgress(
    target: Float,
    animateFromZero: Boolean,
    delayMillis: Int = 0,
    durationMillis: Int = 800
): State<Float> {
    val reduceMotion = LocalReduceMotion.current
    val clamped = target.coerceIn(0f, 1f)
    val progress = remember { Animatable(if (animateFromZero && !reduceMotion) 0f else clamped) }
    LaunchedEffect(clamped, reduceMotion) {
        if (reduceMotion) {
            progress.snapTo(clamped)
        } else {
            progress.animateTo(
                targetValue = clamped,
                animationSpec = tween(durationMillis, delayMillis, FastOutSlowInEasing)
            )
        }
    }
    return progress.asState()
}

@Composable
fun animatedCount(target: Int, animateFromZero: Boolean): State<Int> {
    val reduceMotion = LocalReduceMotion.current
    val value = remember { Animatable(if (animateFromZero && !reduceMotion) 0f else target.toFloat()) }
    LaunchedEffect(target, reduceMotion) {
        if (reduceMotion) {
            value.snapTo(target.toFloat())
        } else {
            value.animateTo(
                targetValue = target.toFloat(),
                animationSpec = tween(COUNT_DURATION_MS, easing = FastOutSlowInEasing)
            )
        }
    }
    return remember { derivedStateOf { value.value.toInt() } }
}
