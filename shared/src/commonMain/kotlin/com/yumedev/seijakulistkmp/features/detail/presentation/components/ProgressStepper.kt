package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import androidx.compose.foundation.shape.CornerSize
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.Plus
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToLong

object ProgressStepperDefaults {
    val Height = 48.dp
    val DecrementWidth = 48.dp
    val IncrementWidth = 64.dp
    val Spacing = 2.dp
    val OuterRadius = 24.dp
    val InnerRadius = 8.dp
    const val RepeatStartDelayMillis = 400L
    const val RepeatInitialIntervalMillis = 120L
    const val RepeatMinIntervalMillis = 40L
    const val RepeatAcceleration = 0.85f
}

internal fun nextRepeatInterval(current: Long): Long = max(
    ProgressStepperDefaults.RepeatMinIntervalMillis,
    (current * ProgressStepperDefaults.RepeatAcceleration).roundToLong()
)

@Composable
fun ProgressStepperButtons(
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canDecrement: Boolean,
    canIncrement: Boolean,
    decrementLabel: String,
    incrementLabel: String,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ProgressStepperDefaults.Spacing),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        RepeatingStepButton(
            icon = TablerIcons.Outlined.Minus,
            label = decrementLabel,
            onStep = onDecrement,
            enabled = canDecrement,
            leading = true,
            width = ProgressStepperDefaults.DecrementWidth,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        RepeatingStepButton(
            icon = TablerIcons.Outlined.Plus,
            label = incrementLabel,
            onStep = onIncrement,
            enabled = canIncrement,
            leading = false,
            width = ProgressStepperDefaults.IncrementWidth,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
private fun RepeatingStepButton(
    icon: ImageVector,
    label: String,
    onStep: () -> Unit,
    enabled: Boolean,
    leading: Boolean,
    width: Dp,
    containerColor: Color,
    contentColor: Color,
) {
    val motion = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val currentOnStep by rememberUpdatedState(onStep)
    val currentEnabled by rememberUpdatedState(enabled)

    val innerRadius by animateDpAsState(
        targetValue = if (pressed && enabled) ProgressStepperDefaults.OuterRadius else ProgressStepperDefaults.InnerRadius,
        animationSpec = motion.fastSpatialSpec()
    )
    val outer = CornerSize(ProgressStepperDefaults.OuterRadius)
    val inner = CornerSize(innerRadius)
    val shape = if (leading) {
        SmoothCornerShape(topStart = outer, topEnd = inner, bottomEnd = inner, bottomStart = outer)
    } else {
        SmoothCornerShape(topStart = inner, topEnd = outer, bottomEnd = outer, bottomStart = inner)
    }
    val container = if (enabled) containerColor else MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContainerAlpha)
    val content = if (enabled) contentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = DisabledContentAlpha)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = width, height = ProgressStepperDefaults.Height)
            .clip(shape)
            .background(container)
            .indication(interactionSource, ripple())
            .semantics {
                role = Role.Button
                contentDescription = label
                if (!enabled) disabled()
                onClick(label = label) {
                    if (currentEnabled) currentOnStep()
                    currentEnabled
                }
            }
            .pointerInput(interactionSource) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (!currentEnabled) return@awaitEachGesture
                    val press = PressInteraction.Press(down.position)
                    scope.launch { interactionSource.emit(press) }
                    var repeated = false
                    val repeat = scope.launch {
                        delay(ProgressStepperDefaults.RepeatStartDelayMillis)
                        var interval = ProgressStepperDefaults.RepeatInitialIntervalMillis
                        while (isActive && currentEnabled) {
                            repeated = true
                            currentOnStep()
                            delay(interval)
                            interval = nextRepeatInterval(interval)
                        }
                    }
                    val up = waitForUpOrCancellation()
                    repeat.cancel()
                    if (up != null && !repeated && currentEnabled) currentOnStep()
                    scope.launch {
                        interactionSource.emit(
                            if (up != null) PressInteraction.Release(press) else PressInteraction.Cancel(press)
                        )
                    }
                }
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(IconSize)
        )
    }
}

private val IconSize = 22.dp
private const val DisabledContainerAlpha = 0.12f
private const val DisabledContentAlpha = 0.38f
