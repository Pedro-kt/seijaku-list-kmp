package com.yumedev.seijakulistkmp.features.home.presentation.components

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
import androidx.compose.runtime.remember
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

@Composable
fun MediaProgressCard(
    entry: MediaListEntry,
    mediaType: MediaType,
    onUpdateProgress: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    val total = when (mediaType) {
        MediaType.ANIME -> entry.mediaInfo?.totalEpisodes
        MediaType.MANGA -> entry.mediaInfo?.totalChapters
    }

    val canDecrement = entry.progress > 0
    val canIncrement = total == null || entry.progress < total

    val progressText = formatProgress(entry.progress, total, mediaType)

    Card(
        modifier = modifier.width(180.dp),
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

                Text(
                    text = entry.progress.toString(),
                    style = MaterialTheme.typography.titleMedium
                )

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

@Composable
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
