package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
import com.yumedev.seijakulistkmp.ui.components.TopBarButton
import com.yumedev.seijakulistkmp.ui.components.TopBarButtonGroup
import com.yumedev.seijakulistkmp.ui.components.TopBarButtonPosition
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Star
import dev.seyfarth.tablericons.outlined.ArrowLeft
import dev.seyfarth.tablericons.outlined.Share
import dev.seyfarth.tablericons.outlined.Star
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_favorite_title_add
import seijakulistkmp.shared.generated.resources.detail_favorite_title_remove

private const val DETAIL_TITLE_MAX_LINES = 3
private const val EXPANDED_BACKGROUND_ALPHA = 0.5f
private const val FAVORITE_ICON_INITIAL_SCALE = 0.6f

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
        TopBarIconButton(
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

    TopBarButtonGroup(modifier = Modifier.padding(end = 8.dp)) {
        TopBarButton(
            onClick = {
                haptics.toggle(!isFavorite)
                onFavoriteClick()
            },
            position = TopBarButtonPosition.Leading
        ) {
            FavoriteStarIcon(isFavorite = isFavorite)
        }
        TopBarIconButton(
            icon = TablerIcons.Outlined.Share,
            contentDescription = "Share",
            onClick = onShareClick,
            position = TopBarButtonPosition.Trailing
        )
    }
}

@Composable
private fun FavoriteStarIcon(isFavorite: Boolean) {
    val motion = MaterialTheme.motionScheme
    val description = stringResource(
        if (isFavorite) Res.string.detail_favorite_title_remove else Res.string.detail_favorite_title_add
    )

    AnimatedContent(
        targetState = isFavorite,
        transitionSpec = {
            (scaleIn(motion.fastSpatialSpec(), initialScale = FAVORITE_ICON_INITIAL_SCALE) +
                fadeIn(motion.fastEffectsSpec())) togetherWith
                fadeOut(motion.fastEffectsSpec())
        },
        contentAlignment = Alignment.Center,
        label = "favoriteStar"
    ) { favorite ->
        Icon(
            imageVector = if (favorite) TablerIcons.Filled.Star else TablerIcons.Outlined.Star,
            contentDescription = description,
            tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
