package com.yumedev.seijakulistkmp.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class StatusColors(
    val current: Color,
    val completed: Color,
    val planning: Color,
    val paused: Color,
    val dropped: Color,
)

val DefaultStatusColors = StatusColors(
    current = Color(0xFF2196F3),
    completed = Color(0xFF4CAF50),
    planning = Color(0xFF9E9E9E),
    paused = Color(0xFFFFA726),
    dropped = Color(0xFFEF5350),
)

val LocalStatusColors = staticCompositionLocalOf { DefaultStatusColors }
