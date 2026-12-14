package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.detail.presentation.model.EpisodeUiModel
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.DetailFormatters
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Star
import dev.seyfarth.tablericons.outlined.Star
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_episode_number
import seijakulistkmp.shared.generated.resources.detail_episodes
import seijakulistkmp.shared.generated.resources.detail_favorite_episode
import seijakulistkmp.shared.generated.resources.detail_see_all_episodes
import seijakulistkmp.shared.generated.resources.detail_unfavorite_episode

const val EPISODE_PREVIEW_COUNT = 3

@Composable
fun DetailEpisodesPreview(
    episodes: List<EpisodeUiModel>,
    onSeeAllClick: () -> Unit,
    onEpisodeClick: (String) -> Unit,
    onFavoriteToggle: (EpisodeUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    if (episodes.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_episodes))

        episodes.take(EPISODE_PREVIEW_COUNT).forEach { episode ->
            EpisodeRow(
                episode = episode,
                onClick = onEpisodeClick,
                onFavoriteToggle = onFavoriteToggle
            )
        }

        if (episodes.size > EPISODE_PREVIEW_COUNT) {
            OutlinedButton(
                onClick = {
                    haptics.tick()
                    onSeeAllClick()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(responsive.buttonHeight / 2)
            ) {
                Text(
                    text = stringResource(Res.string.detail_see_all_episodes, episodes.size),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun EpisodeRow(
    episode: EpisodeUiModel,
    onClick: (String) -> Unit,
    onFavoriteToggle: (EpisodeUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val numberLabel = episode.displayNumber?.let { stringResource(Res.string.detail_episode_number, it) }
    val title = episode.title ?: numberLabel.orEmpty()
    val supporting = DetailFormatters.joinMetadata(
        listOf(numberLabel.takeIf { episode.title != null }, episode.site)
    )
    val url = episode.url
    val shape = SmoothCornerShape(responsive.cornerRadius)
    val color = MaterialTheme.colorScheme.surfaceContainer

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(responsive.smallPadding),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {},
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .width(responsive.cardWidth)
                        .aspectRatio(16f / 9f),
                    shape = SmoothCornerShape(responsive.mediumSpacing),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    if (!episode.thumbnail.isNullOrBlank()) {
                        AsyncImage(
                            model = episode.thumbnail,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else if (episode.displayNumber != null) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = episode.displayNumber.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(responsive.smallPadding / 2)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (supporting.isNotEmpty()) {
                        Text(
                            text = supporting,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconToggleButton(
                checked = episode.isFavorite,
                onCheckedChange = { checked ->
                    haptics.toggle(checked)
                    onFavoriteToggle(episode)
                }
            ) {
                Icon(
                    imageVector = if (episode.isFavorite) TablerIcons.Filled.Star else TablerIcons.Outlined.Star,
                    contentDescription = stringResource(
                        if (episode.isFavorite) Res.string.detail_unfavorite_episode else Res.string.detail_favorite_episode
                    ),
                    tint = if (episode.isFavorite) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }

    if (url != null) {
        Surface(
            onClick = {
                haptics.tick()
                onClick(url)
            },
            shape = shape,
            color = color,
            modifier = modifier.fillMaxWidth(),
            content = rowContent
        )
    } else {
        Surface(
            shape = shape,
            color = color,
            modifier = modifier.fillMaxWidth(),
            content = rowContent
        )
    }
}
