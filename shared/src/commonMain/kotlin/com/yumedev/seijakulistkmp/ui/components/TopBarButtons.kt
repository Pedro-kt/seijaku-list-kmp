package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape

enum class TopBarButtonPosition { Single, Leading, Middle, Trailing }

object TopBarButtonDefaults {
    val Height = 40.dp
    val GroupItemWidth = 48.dp
    val TouchTarget = 48.dp
    val GroupSpacing = 2.dp
    val OuterRadius = 20.dp
    val InnerRadius = 8.dp
    val PressedSingleRadius = 12.dp
    const val DisabledContentAlpha = 0.38f
}

internal data class TopBarButtonCorners(val start: Dp, val end: Dp)

internal fun topBarButtonCorners(position: TopBarButtonPosition, pressed: Boolean): TopBarButtonCorners {
    val outer = TopBarButtonDefaults.OuterRadius
    val inner = if (pressed) TopBarButtonDefaults.OuterRadius else TopBarButtonDefaults.InnerRadius
    return when (position) {
        TopBarButtonPosition.Single -> {
            val radius = if (pressed) TopBarButtonDefaults.PressedSingleRadius else outer
            TopBarButtonCorners(radius, radius)
        }
        TopBarButtonPosition.Leading -> TopBarButtonCorners(outer, inner)
        TopBarButtonPosition.Middle -> TopBarButtonCorners(inner, inner)
        TopBarButtonPosition.Trailing -> TopBarButtonCorners(inner, outer)
    }
}

@Composable
fun TopBarButtonGroup(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(TopBarButtonDefaults.GroupSpacing),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
        content = content
    )
}

@Composable
fun TopBarButton(
    onClick: () -> Unit,
    position: TopBarButtonPosition,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = if (position == TopBarButtonPosition.Single) TopBarButtonDefaults.Height else TopBarButtonDefaults.GroupItemWidth,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    content: @Composable () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val corners = topBarButtonCorners(position, pressed && enabled)
    val start by animateDpAsState(corners.start, motion.fastSpatialSpec())
    val end by animateDpAsState(corners.end, motion.fastSpatialSpec())

    val touchArea = if (position == TopBarButtonPosition.Single) {
        modifier.size(TopBarButtonDefaults.TouchTarget)
    } else {
        modifier.height(TopBarButtonDefaults.TouchTarget)
    }

    Box(contentAlignment = Alignment.Center, modifier = touchArea) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = SmoothCornerShape(
                topStart = CornerSize(start),
                topEnd = CornerSize(end),
                bottomEnd = CornerSize(end),
                bottomStart = CornerSize(start)
            ),
            color = containerColor,
            contentColor = if (enabled) contentColor else contentColor.copy(alpha = TopBarButtonDefaults.DisabledContentAlpha),
            interactionSource = interactionSource,
            modifier = Modifier
                .width(width)
                .height(TopBarButtonDefaults.Height)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}

@Composable
fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    position: TopBarButtonPosition = TopBarButtonPosition.Single,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    TopBarButton(
        onClick = onClick,
        position = position,
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}
