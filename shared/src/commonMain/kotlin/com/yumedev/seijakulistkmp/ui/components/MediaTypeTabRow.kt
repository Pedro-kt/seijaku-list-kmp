package com.yumedev.seijakulistkmp.ui.components

import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Book
import dev.seyfarth.tablericons.outlined.DeviceTv
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.nav_anime
import seijakulistkmp.shared.generated.resources.nav_manga

const val ANIME_TAB_INDEX = 0
const val MANGA_TAB_INDEX = 1

@Composable
fun MediaTypeTabRow(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                Box(
                    Modifier
                        .tabIndicatorOffset(tabPositions[selectedIndex])
                        .wrapContentSize(Alignment.Center)
                        .width(120.dp)
                        .height(responsive.smallPadding)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = SmoothCornerShape(topStart = responsive.mediumPadding, topEnd = responsive.mediumPadding)
                        )
                )
            }
        }
    ) {
        MediaTypeTab(
            selected = selectedIndex == ANIME_TAB_INDEX,
            icon = TablerIcons.Outlined.DeviceTv,
            label = stringResource(Res.string.nav_anime),
            onClick = { onSelect(ANIME_TAB_INDEX) }
        )
        MediaTypeTab(
            selected = selectedIndex == MANGA_TAB_INDEX,
            icon = TablerIcons.Outlined.Book,
            label = stringResource(Res.string.nav_manga),
            onClick = { onSelect(MANGA_TAB_INDEX) }
        )
    }
}

@Composable
private fun MediaTypeTab(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    Tab(
        selected = selected,
        onClick = onClick,
        text = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = null)
                Text(text = label, style = MaterialTheme.typography.titleMedium)
            }
        }
    )
}
