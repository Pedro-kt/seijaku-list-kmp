package com.yumedev.seijakulistkmp.core.haptics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

expect val supportsHaptics: Boolean

@Stable
class AppHaptics(
    private val feedback: HapticFeedback?,
    val enabled: Boolean,
) {
    fun confirm() = perform(HapticFeedbackType.Confirm)

    fun toggle(on: Boolean) = perform(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)

    fun tick() = perform(HapticFeedbackType.SegmentTick)

    fun longPress() = perform(HapticFeedbackType.LongPress)

    private fun perform(type: HapticFeedbackType) {
        if (enabled) feedback?.performHapticFeedback(type)
    }
}

val LocalAppHaptics = staticCompositionLocalOf { AppHaptics(feedback = null, enabled = false) }

@Composable
fun ProvideAppHaptics(
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    val feedback = LocalHapticFeedback.current
    val haptics = remember(feedback, enabled) {
        AppHaptics(feedback = feedback, enabled = enabled && supportsHaptics)
    }
    CompositionLocalProvider(LocalAppHaptics provides haptics, content = content)
}
