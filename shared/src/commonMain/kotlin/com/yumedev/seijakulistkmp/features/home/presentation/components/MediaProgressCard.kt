package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Plus

@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    onUpdateProgress: (Int) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    val total = when (mediaType) {
        MediaType.ANIME -> entry.mediaInfo?.totalEpisodes
        MediaType.MANGA -> entry.mediaInfo?.totalChapters
    }

    val canIncrement = remember(entry.progress, total) {
        total == null || entry.progress < total
    }

    val targetProgressPercentage = remember(entry.progress, total) {
        if (total != null && total > 0) {
            entry.progress.toFloat() / total.toFloat()
        } else {
            0f
        }
    }

    val animatedProgressPercentage by animateFloatAsState(
        targetValue = targetProgressPercentage,
        animationSpec = tween(durationMillis = 300)
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .width(280.dp)
            .height(responsive.continueWatchingCardHeight),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
            ) {
                AsyncImage(
                    model = entry.mediaInfo?.coverImage,
                    contentDescription = null,
                    modifier = Modifier
                        .width(70.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            top = responsive.smallPadding,
                            bottom = responsive.smallPadding
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.mediaInfo?.title ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = responsive.smallPadding)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = entry.progress,
                            transitionSpec = {
                                if (targetState > initialState) {
                                    (slideInVertically(
                                        animationSpec = tween(300),
                                        initialOffsetY = { it }
                                    ) + fadeIn(animationSpec = tween(300))).togetherWith(
                                        slideOutVertically(
                                            animationSpec = tween(300),
                                            targetOffsetY = { -it }
                                        ) + fadeOut(animationSpec = tween(300))
                                    )
                                } else {
                                    (slideInVertically(
                                        animationSpec = tween(300),
                                        initialOffsetY = { -it }
                                    ) + fadeIn(animationSpec = tween(300))).togetherWith(
                                        slideOutVertically(
                                            animationSpec = tween(300),
                                            targetOffsetY = { it }
                                        ) + fadeOut(animationSpec = tween(300))
                                    )
                                }
                            },
                            label = "progressNumber"
                        ) { progress ->
                            Text(
                                text = formatProgress(progress, total, mediaType),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = responsive.smallPadding)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(topStart = 16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (canIncrement) {
                                        onUpdateProgress(entry.progress + 1)
                                    }
                                },
                                enabled = canIncrement,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = TablerIcons.Outlined.Plus,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgressPercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
            )
        }
    }
}

private fun formatProgress(
    progress: Int,
    total: Int?,
    mediaType: MediaType
): String {
    val typeLabel = when (mediaType) {
        MediaType.ANIME -> "Ep"
        MediaType.MANGA -> "Cap"
    }

    val totalText = total?.toString() ?: "?"

    return "$typeLabel. $progress / $totalText"
}
