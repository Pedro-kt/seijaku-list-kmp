package com.yumedev.seijakulistkmp.core.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.Color

data class ImageColors(
    val dominant: Color,
    val vibrant: Color
)

@Composable
expect fun rememberImageColors(
    imageUrl: String?,
    fallbackColor: Color
): State<ImageColors>

fun Color.contrastingContentColor(): Color {
    val luminance = 0.299f * red + 0.587f * green + 0.114f * blue
    return if (luminance > 0.5f) Color.Black else Color.White
}
