package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.search.presentation.model.QuickFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Calendar
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.Dice
import dev.seyfarth.tablericons.outlined.Trophy

@Composable
fun QuickFilterChips(
    onFilterClick: (QuickFilter, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    val filters = listOf(
        QuickFilter.CurrentSeason to TablerIcons.Outlined.Calendar,
        QuickFilter.AiringToday to TablerIcons.Outlined.Clock,
        QuickFilter.Top100 to TablerIcons.Outlined.Trophy,
        QuickFilter.Random to TablerIcons.Outlined.Dice
    )

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
    ) {
        items(filters) { (filter, icon) ->
            val label = filter.toLabel()
            QuickFilterChip(
                filter = filter,
                icon = icon,
                onClick = { onFilterClick(filter, label) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickFilterChip(
    filter: QuickFilter,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = {
            Text(text = filter.toLabel())
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null
            )
        },
        modifier = modifier
    )
}
