package com.yumedev.seijakulistkmp.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
expect fun rememberReduceMotion(): Boolean
