package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Minus
import dev.seyfarth.tablericons.outlined.Plus
import kotlinx.coroutines.delay

@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    onUpdateProgress: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    var isExpanded by remember { mutableStateOf(false) }
    var isTapped by remember { mutableStateOf(false) }

    val showControls = isHovered || isTapped

    LaunchedEffect(isTapped) {
        if (isTapped) {
            delay(3000)
            isTapped = false
        }
    }

    val total = when (mediaType) {
        MediaType.ANIME -> entry.mediaInfo?.totalEpisodes
        MediaType.MANGA -> entry.mediaInfo?.totalChapters
    }

    val canDecrement = remember(entry.progress) { entry.progress > 0 }
    val canIncrement = remember(entry.progress, total) {
        total == null || entry.progress < total
    }

    val progressText = remember(entry.progress, total, mediaType) {
        formatProgress(entry.progress, total, mediaType)
    }

    val cardWidth by animateDpAsState(
        targetValue = if (showControls) 240.dp else 180.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardWidth"
    )

    LaunchedEffect(showControls) {
        isExpanded = showControls
    }

    Card(
        modifier = modifier
            .width(cardWidth)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                isTapped = !isTapped
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Column(
            modifier = Modifier.padding(responsive.smallPadding)
        ) {
            AsyncImage(
                model = entry.mediaInfo?.coverImage,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )

            Spacer(modifier = Modifier.height(responsive.smallSpacing))

            Text(
                text = entry.mediaInfo?.title ?: "",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(responsive.smallSpacing))

            Text(
                text = progressText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(responsive.smallSpacing))

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = 250,
                        easing = FastOutSlowInEasing
                    )
                ) + slideInHorizontally(
                    animationSpec = tween(
                        durationMillis = 250,
                        easing = FastOutSlowInEasing
                    )
                ),
                exit = fadeOut(
                    animationSpec = tween(
                        durationMillis = 250,
                        easing = FastOutSlowInEasing
                    )
                ) + slideOutHorizontally(
                    animationSpec = tween(
                        durationMillis = 250,
                        easing = FastOutSlowInEasing
                    )
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onUpdateProgress(entry.progress - 1) },
                        enabled = canDecrement,
                        modifier = Modifier
                            .size(32.dp)
                            .alpha(if (canDecrement) 1f else 0.38f)
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.Minus,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedContent(
                        targetState = entry.progress,
                        transitionSpec = {
                            if (targetState > initialState) {
                                (slideInVertically(
                                    animationSpec = tween(200),
                                    initialOffsetY = { it }
                                ) + fadeIn(animationSpec = tween(200))).togetherWith(
                                    slideOutVertically(
                                        animationSpec = tween(200),
                                        targetOffsetY = { -it }
                                    ) + fadeOut(animationSpec = tween(200))
                                )
                            } else {
                                (slideInVertically(
                                    animationSpec = tween(200),
                                    initialOffsetY = { -it }
                                ) + fadeIn(animationSpec = tween(200))).togetherWith(
                                    slideOutVertically(
                                        animationSpec = tween(200),
                                        targetOffsetY = { it }
                                    ) + fadeOut(animationSpec = tween(200))
                                )
                            }
                        },
                        label = "progressNumber"
                    ) { progress ->
                        Text(
                            text = progress.toString(),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    IconButton(
                        onClick = { onUpdateProgress(entry.progress + 1) },
                        enabled = canIncrement,
                        modifier = Modifier
                            .size(32.dp)
                            .alpha(if (canIncrement) 1f else 0.38f)
                    ) {
                        Icon(
                            imageVector = TablerIcons.Outlined.Plus,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatProgress(
    progress: Int,
    total: Int?,
    mediaType: MediaType
): String {
    val typeLabel = when (mediaType) {
        MediaType.ANIME -> "Episodio"
        MediaType.MANGA -> "Capítulo"
    }

    val totalText = total?.toString() ?: "?"

    return "$typeLabel $progress/$totalText"
}
