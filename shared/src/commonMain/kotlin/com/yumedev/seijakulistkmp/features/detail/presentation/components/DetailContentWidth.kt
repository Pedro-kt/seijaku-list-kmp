package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

internal val DetailContentMaxWidth = 840.dp

@Composable
internal fun DetailContentWidth(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = DetailContentMaxWidth)
                .fillMaxWidth()
        ) {
            content()
        }
    }
}

@Composable
internal fun DetailFullBleed(
    modifier: Modifier = Modifier,
    content: @Composable (contentInset: Dp) -> Unit
) {
    val horizontalPadding = ResponsiveTheme.values.horizontalPadding
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val sideSpace = ((maxWidth - DetailContentMaxWidth) / 2).coerceAtLeast(0.dp)
        content(sideSpace + horizontalPadding)
    }
}
