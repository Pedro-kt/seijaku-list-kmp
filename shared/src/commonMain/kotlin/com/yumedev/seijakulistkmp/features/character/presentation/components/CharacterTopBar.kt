package com.yumedev.seijakulistkmp.features.character.presentation.components

import androidx.compose.foundation.layout.Box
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
import dev.seyfarth.tablericons.outlined.Star

private const val CHARACTER_TITLE_MAX_LINES = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterTopBar(
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    isFavorite: Boolean = false,
    title: String? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    modifier: Modifier = Modifier
) {
    val navigationIcon: @Composable () -> Unit = {
        CircleAction(
            icon = TablerIcons.Outlined.ArrowLeft,
            contentDescription = "Back",
            onClick = onBackClick,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
    val haptics = LocalAppHaptics.current
    val actions: @Composable () -> Unit = {
        CircleAction(
            icon = TablerIcons.Outlined.Star,
            contentDescription = "Favorite",
            onClick = {
                haptics.toggle(!isFavorite)
                onFavoriteClick()
            },
            contentColor = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(end = 4.dp)
        )
    }

    if (scrollBehavior != null && title != null) {
        CollapsingTopBar(
            title = title,
            scrollBehavior = scrollBehavior,
            navigationIcon = navigationIcon,
            actions = { actions() },
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            expandedTitleMaxLines = CHARACTER_TITLE_MAX_LINES,
            modifier = modifier
        )
    } else {
        CollapsingTopBar(
            title = title.orEmpty(),
            collapsedFraction = 1f,
            navigationIcon = navigationIcon,
            actions = { actions() },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = modifier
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
