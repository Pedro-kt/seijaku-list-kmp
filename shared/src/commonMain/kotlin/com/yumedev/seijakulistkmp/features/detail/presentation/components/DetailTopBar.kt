package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import dev.seyfarth.tablericons.outlined.Share
import dev.seyfarth.tablericons.outlined.Star

private const val DETAIL_TITLE_MAX_LINES = 3
private const val EXPANDED_BACKGROUND_ALPHA = 0.5f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopBar(
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
    isFavorite: Boolean = false,
    title: String? = null,
    backgroundColor: Color? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    modifier: Modifier = Modifier
) {
    val expandedColor = backgroundColor?.copy(alpha = EXPANDED_BACKGROUND_ALPHA) ?: Color.Transparent
    val navigationIcon: @Composable () -> Unit = {
        CircleAction(
            icon = TablerIcons.Outlined.ArrowLeft,
            contentDescription = "Back",
            onClick = onBackClick,
            modifier = Modifier.padding(start = 4.dp)
        )
    }

    if (scrollBehavior != null && title != null) {
        CollapsingTopBar(
            title = title,
            scrollBehavior = scrollBehavior,
            navigationIcon = navigationIcon,
            actions = {
                DetailActions(
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    onShareClick = onShareClick
                )
            },
            expandedContainerColor = expandedColor,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            expandedTitleMaxLines = DETAIL_TITLE_MAX_LINES,
            modifier = modifier
        )
    } else {
        CollapsingTopBar(
            title = title.orEmpty(),
            collapsedFraction = 1f,
            navigationIcon = navigationIcon,
            actions = {
                DetailActions(
                    isFavorite = isFavorite,
                    onFavoriteClick = onFavoriteClick,
                    onShareClick = onShareClick
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = modifier
        )
    }
}

@Composable
private fun DetailActions(
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    val haptics = LocalAppHaptics.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 4.dp)
    ) {
        CircleAction(
            icon = TablerIcons.Outlined.Star,
            contentDescription = "Favorite",
            onClick = {
                haptics.toggle(!isFavorite)
                onFavoriteClick()
            },
            contentColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )

        CircleAction(
            icon = TablerIcons.Outlined.Share,
            contentDescription = "Share",
            onClick = onShareClick
        )
    }
}

@Composable
private fun CircleAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(48.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            modifier = Modifier.size(40.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = contentColor
                )
            }
        }
    }
}
