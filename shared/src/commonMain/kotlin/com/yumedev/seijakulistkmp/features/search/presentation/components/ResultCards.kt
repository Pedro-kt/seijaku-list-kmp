package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.presentation.model.CharacterResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusColor
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusIcon
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Star
import dev.seyfarth.tablericons.outlined.Bookmark
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.chapters_short
import seijakulistkmp.shared.generated.resources.detail_chapters_count
import seijakulistkmp.shared.generated.resources.detail_episodes_count
import seijakulistkmp.shared.generated.resources.episodes_suffix
import seijakulistkmp.shared.generated.resources.filter_status_airing
import seijakulistkmp.shared.generated.resources.filter_status_finished
import seijakulistkmp.shared.generated.resources.filter_status_publishing
import seijakulistkmp.shared.generated.resources.filter_status_upcoming
import seijakulistkmp.shared.generated.resources.nav_anime
import seijakulistkmp.shared.generated.resources.nav_manga
import seijakulistkmp.shared.generated.resources.search_add_to_list
import seijakulistkmp.shared.generated.resources.search_edit_in_list
import seijakulistkmp.shared.generated.resources.search_in_list
import seijakulistkmp.shared.generated.resources.search_more_appearances
import seijakulistkmp.shared.generated.resources.search_open_detail
import seijakulistkmp.shared.generated.resources.search_role_background
import seijakulistkmp.shared.generated.resources.search_role_main
import seijakulistkmp.shared.generated.resources.search_role_supporting
import seijakulistkmp.shared.generated.resources.search_score
import seijakulistkmp.shared.generated.resources.search_status_cancelled
import seijakulistkmp.shared.generated.resources.search_status_hiatus

private val CoverWidth = 76.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaResultCard(
    item: MediaResultUi,
    listStatus: MediaListStatus?,
    onClick: () -> Unit,
    onListClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val mediaTypeLabel = mediaTypeLabel(item.mediaType)
    val statusLabel = item.status?.let { mediaStatusLabel(it, item.mediaType) }
    val listLabel = listStatus?.statusLabel(item.mediaType)
    val scoreText = item.score?.let { formatScore(it) }
    val countVisual = when (item.mediaType) {
        MediaType.ANIME -> item.episodes?.let { "$it ${stringResource(Res.string.episodes_suffix)}" }
        MediaType.MANGA -> item.chapters?.let { "$it ${stringResource(Res.string.chapters_short)}" }
    }
    val countSpoken = when (item.mediaType) {
        MediaType.ANIME -> item.episodes?.let { stringResource(Res.string.detail_episodes_count, it) }
        MediaType.MANGA -> item.chapters?.let { stringResource(Res.string.detail_chapters_count, it) }
    }
    val description = listOfNotNull(
        item.title,
        mediaTypeLabel,
        item.formatLabel,
        item.year?.toString(),
        scoreText?.let { stringResource(Res.string.search_score, it) },
        statusLabel,
        countSpoken,
        listLabel?.let { stringResource(Res.string.search_in_list, it) }
    ).joinToString(", ")
    val metadata = listOfNotNull(item.year?.toString(), item.formatLabel, countVisual).joinToString(" · ")
    val openLabel = stringResource(Res.string.search_open_detail)
    val listActionLabel = if (listStatus != null) {
        stringResource(Res.string.search_edit_in_list, item.title)
    } else {
        stringResource(Res.string.search_add_to_list, item.title)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            .padding(horizontal = responsive.horizontalPadding, vertical = responsive.mediumSpacing),
        horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = item.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(CoverWidth)
                .aspectRatio(0.7f)
                .clip(MaterialTheme.shapes.medium)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!item.nativeTitle.isNullOrBlank()) {
                Text(
                    text = item.nativeTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing),
                verticalArrangement = Arrangement.spacedBy(responsive.smallPadding),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (scoreText != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = TablerIcons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " $scoreText",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (metadata.isNotEmpty()) {
                    Text(
                        text = metadata,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing),
                verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
            ) {
                if (statusLabel != null) {
                    InfoBadge(
                        text = statusLabel,
                        container = MaterialTheme.colorScheme.surfaceContainerHighest,
                        content = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (listStatus != null && listLabel != null) {
                    InfoBadge(
                        text = listLabel,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        content = MaterialTheme.colorScheme.onPrimaryContainer,
                        dotColor = listStatus.statusColor()
                    )
                }
            }
        }
        FilledTonalIconButton(
            onClick = onListClick,
            colors = if (listStatus != null) {
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                IconButtonDefaults.filledTonalIconButtonColors()
            },
            modifier = Modifier.semantics { contentDescription = listActionLabel }
        ) {
            Icon(
                imageVector = when {
                    listStatus != null -> listStatus.statusIcon()
                    else -> TablerIcons.Outlined.Bookmark
                },
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterResultCard(
    item: CharacterResultUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val shown = item.appearances.take(2)
    val extra = item.appearances.size - shown.size
    val appearanceTexts = shown.map { appearance ->
        val role = appearance.role?.let { characterRoleLabel(it) }
        if (role != null) "${appearance.title} · $role" else appearance.title
    }
    val moreText = if (extra > 0) stringResource(Res.string.search_more_appearances, extra) else null
    val description = (listOfNotNull(item.name, item.nativeName) + appearanceTexts + listOfNotNull(moreText))
        .joinToString(", ")
    val openLabel = stringResource(Res.string.search_open_detail)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onClick)
            .padding(horizontal = responsive.horizontalPadding, vertical = responsive.mediumSpacing),
        horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding / 2)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.nativeName.isNullOrBlank()) {
                Text(
                    text = item.nativeName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            appearanceTexts.forEach { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (moreText != null) {
                Text(
                    text = moreText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun InfoBadge(
    text: String,
    container: Color,
    content: Color,
    dotColor: Color? = null
) {
    val responsive = ResponsiveTheme.values
    Surface(
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content
    ) {
        Row(
            modifier = Modifier.padding(horizontal = responsive.smallSpacing, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (dotColor != null) {
                Surface(
                    modifier = Modifier.size(8.dp),
                    shape = CircleShape,
                    color = dotColor
                ) {}
            }
            Text(text = text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun mediaTypeLabel(mediaType: MediaType): String = when (mediaType) {
    MediaType.ANIME -> stringResource(Res.string.nav_anime)
    MediaType.MANGA -> stringResource(Res.string.nav_manga)
}

@Composable
private fun mediaStatusLabel(status: String, mediaType: MediaType): String? = when (status) {
    "RELEASING" -> if (mediaType == MediaType.ANIME) {
        stringResource(Res.string.filter_status_airing)
    } else {
        stringResource(Res.string.filter_status_publishing)
    }
    "FINISHED" -> stringResource(Res.string.filter_status_finished)
    "NOT_YET_RELEASED" -> stringResource(Res.string.filter_status_upcoming)
    "CANCELLED" -> stringResource(Res.string.search_status_cancelled)
    "HIATUS" -> stringResource(Res.string.search_status_hiatus)
    else -> null
}

@Composable
private fun characterRoleLabel(role: String): String? = when (role) {
    "MAIN" -> stringResource(Res.string.search_role_main)
    "SUPPORTING" -> stringResource(Res.string.search_role_supporting)
    "BACKGROUND" -> stringResource(Res.string.search_role_background)
    else -> null
}

fun formatScore(score: Double): String {
    val tenths = kotlin.math.round(score * 10).toInt()
    return "${tenths / 10}.${tenths % 10}"
}
