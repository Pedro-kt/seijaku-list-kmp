package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.search.domain.model.AnimeSeason
import com.yumedev.seijakulistkmp.features.search.presentation.model.QuickFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import com.yumedev.seijakulistkmp.features.search.presentation.model.toSubtitle
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.BookUpload
import dev.seyfarth.tablericons.outlined.Calendar
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.Dice
import dev.seyfarth.tablericons.outlined.Flame
import dev.seyfarth.tablericons.outlined.Trophy
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private fun QuickFilter.icon(): ImageVector = when (this) {
    QuickFilter.CurrentSeason -> TablerIcons.Outlined.Calendar
    QuickFilter.AiringToday -> TablerIcons.Outlined.Clock
    QuickFilter.Top100 -> TablerIcons.Outlined.Trophy
    QuickFilter.Random -> TablerIcons.Outlined.Dice
    QuickFilter.Publishing -> TablerIcons.Outlined.BookUpload
    QuickFilter.Popular -> TablerIcons.Outlined.Flame
}

private data class QuickActionColors(val container: Color, val content: Color)

@Composable
private fun quickActionColors(index: Int): QuickActionColors {
    val scheme = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> QuickActionColors(scheme.primaryContainer, scheme.onPrimaryContainer)
        1 -> QuickActionColors(scheme.secondaryContainer, scheme.onSecondaryContainer)
        else -> QuickActionColors(scheme.tertiaryContainer, scheme.onTertiaryContainer)
    }
}

@Composable
fun QuickActionCards(
    mediaType: MediaType,
    onActionClick: (QuickFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val (season, year) = remember {
        val date = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        AnimeSeason.fromMonth(date.monthNumber) to date.year
    }
    val actions = QuickFilter.forMediaType(mediaType)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
    ) {
        actions.chunked(2).forEachIndexed { rowIndex, rowActions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
            ) {
                rowActions.forEachIndexed { columnIndex, action ->
                    QuickActionCard(
                        title = action.toLabel(),
                        subtitle = action.toSubtitle(season, year, mediaType),
                        icon = action.icon(),
                        colors = quickActionColors(rowIndex * 2 + columnIndex),
                        onClick = { onActionClick(action) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowActions.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: QuickActionColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 0.96f else 1f,
        animationSpec = if (reduceMotion) snap() else spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
    )
    val iconCorner by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 50f else 30f,
        animationSpec = if (reduceMotion) snap() else spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
    )

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 64.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics(mergeDescendants = true) { role = Role.Button }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = responsive.mediumPadding, vertical = responsive.smallPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(iconCorner.toInt()),
                    color = colors.container,
                    contentColor = colors.content
                ) {}
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.content,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
