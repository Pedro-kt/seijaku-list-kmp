package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.yumedev.seijakulistkmp.features.detail.presentation.model.DetailStatsUiModel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Heart
import dev.seyfarth.tablericons.filled.Star
import dev.seyfarth.tablericons.outlined.Calendar
import dev.seyfarth.tablericons.outlined.Flame
import dev.seyfarth.tablericons.outlined.Trophy
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_average_score
import seijakulistkmp.shared.generated.resources.detail_popularity
import seijakulistkmp.shared.generated.resources.detail_ranking

private data class StatTone(
    val container: Color,
    val content: Color,
    val accent: Color,
    val onAccent: Color
)

private data class StatSegment(
    val value: String,
    val label: String,
    val icon: ImageVector,
    val polygon: RoundedPolygon,
    val tone: StatTone
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailStats(
    stats: DetailStatsUiModel,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val scheme = MaterialTheme.colorScheme
    val primaryTone = StatTone(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary, scheme.onPrimary)
    val secondaryTone = StatTone(scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.secondary, scheme.onSecondary)
    val tertiaryTone = StatTone(scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary, scheme.onTertiary)

    val segments = listOfNotNull(
        stats.averageScore?.let {
            StatSegment(it, stringResource(Res.string.detail_average_score), TablerIcons.Filled.Star, MaterialShapes.Cookie9Sided, primaryTone)
        },
        stats.ranking?.let {
            StatSegment(it, stringResource(Res.string.detail_ranking), TablerIcons.Outlined.Trophy, MaterialShapes.Cookie6Sided, secondaryTone)
        },
        stats.popularity?.let {
            StatSegment(it, stringResource(Res.string.detail_popularity), TablerIcons.Outlined.Flame, MaterialShapes.Clover4Leaf, tertiaryTone)
        }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
    ) {
        if (segments.isNotEmpty()) {
            ConnectedStats(segments)
        }

        if (stats.periodRanking != null || stats.favourites != null) {
            StatChips(
                periodRanking = stats.periodRanking,
                favourites = stats.favourites,
                periodTone = secondaryTone,
                favouritesTone = tertiaryTone
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ConnectedStats(segments: List<StatSegment>) {
    val responsive = ResponsiveTheme.values
    val outer = responsive.cornerRadius * 2
    val gap = ButtonGroupDefaults.ConnectedSpaceBetween

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val available = (maxWidth - gap * (segments.size - 1)) / segments.size
        val horizontal = segments.size > 1 && available >= MinSegmentWidth * fontScale

        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                segments.forEachIndexed { index, segment ->
                    StatTile(
                        segment = segment,
                        shape = connectedShape(
                            first = index == 0,
                            last = index == segments.lastIndex,
                            horizontal = true,
                            outer = outer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                segments.forEachIndexed { index, segment ->
                    StatRow(
                        segment = segment,
                        shape = connectedShape(
                            first = index == 0,
                            last = index == segments.lastIndex,
                            horizontal = false,
                            outer = outer
                        )
                    )
                }
            }
        }
    }
}

internal fun connectedShape(first: Boolean, last: Boolean, horizontal: Boolean, outer: Dp): Shape {
    val start = if (first) outer else InnerCorner
    val end = if (last) outer else InnerCorner
    return if (horizontal) {
        SmoothCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end)
    } else {
        SmoothCornerShape(topStart = start, topEnd = start, bottomStart = end, bottomEnd = end)
    }
}

@Composable
private fun StatTile(
    segment: StatSegment,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = shape,
        color = segment.tone.container,
        contentColor = segment.tone.content
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = responsive.mediumPadding + responsive.smallPadding,
                vertical = responsive.largePadding
            ),
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            StatIcon(segment)
            Text(
                text = segment.value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(top = responsive.smallPadding)
            )
            Text(
                text = segment.label,
                style = MaterialTheme.typography.labelMedium,
                color = segment.tone.content.copy(alpha = LABEL_ALPHA),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatRow(
    segment: StatSegment,
    shape: Shape
) {
    val responsive = ResponsiveTheme.values
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = shape,
        color = segment.tone.container,
        contentColor = segment.tone.content
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = responsive.minTouchTarget)
                .padding(
                    horizontal = responsive.mediumPadding + responsive.smallPadding,
                    vertical = responsive.mediumPadding + responsive.smallPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding + responsive.smallPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatIcon(segment)
            Text(
                text = segment.label,
                style = MaterialTheme.typography.bodyLarge,
                color = segment.tone.content.copy(alpha = LABEL_ALPHA),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = segment.value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatIcon(segment: StatSegment) {
    DetailShapeIcon(
        icon = segment.icon,
        polygon = segment.polygon,
        color = segment.tone.accent,
        iconTint = segment.tone.onAccent,
        size = StatIconContainer,
        iconSize = StatIconSize
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DetailShapeIcon(
    icon: ImageVector,
    polygon: RoundedPolygon,
    color: Color,
    iconTint: Color,
    size: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    val shape = polygon.toShape()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(color = color, shape = shape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatChips(
    periodRanking: String?,
    favourites: String?,
    periodTone: StatTone,
    favouritesTone: StatTone
) {
    val responsive = ResponsiveTheme.values
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(responsive.smallPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
    ) {
        periodRanking?.let {
            StatChip(TablerIcons.Outlined.Calendar, it, MaterialShapes.Cookie4Sided, periodTone)
        }
        favourites?.let {
            StatChip(TablerIcons.Filled.Heart, it, MaterialShapes.Cookie4Sided, favouritesTone)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatChip(
    icon: ImageVector,
    text: String,
    polygon: RoundedPolygon,
    tone: StatTone
) {
    val responsive = ResponsiveTheme.values
    Surface(
        shape = SmoothCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics(mergeDescendants = true) {}
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = ChipHeight)
                .padding(
                    start = responsive.smallPadding,
                    end = responsive.mediumPadding + responsive.smallPadding,
                    top = responsive.smallPadding,
                    bottom = responsive.smallPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailShapeIcon(
                icon = icon,
                polygon = polygon,
                color = tone.accent,
                iconTint = tone.onAccent,
                size = ChipIconContainer,
                iconSize = ChipIconSize
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val MinSegmentWidth = 92.dp
private val InnerCorner = 6.dp
private val StatIconContainer = 36.dp
private val StatIconSize = 18.dp
internal val ChipHeight = 36.dp
internal val ChipIconContainer = 26.dp
internal val ChipIconSize = 14.dp
private const val LABEL_ALPHA = 0.8f
