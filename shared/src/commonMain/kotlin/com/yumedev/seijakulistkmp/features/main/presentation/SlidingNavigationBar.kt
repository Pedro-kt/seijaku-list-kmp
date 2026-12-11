package com.yumedev.seijakulistkmp.features.main.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Book
import dev.seyfarth.tablericons.filled.DeviceTv
import dev.seyfarth.tablericons.filled.Home
import dev.seyfarth.tablericons.filled.User
import dev.seyfarth.tablericons.outlined.Book
import dev.seyfarth.tablericons.outlined.DeviceTv
import dev.seyfarth.tablericons.outlined.Home
import dev.seyfarth.tablericons.outlined.Search
import dev.seyfarth.tablericons.outlined.User
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val IndicatorWidth = 64.dp
private val IndicatorHeight = 32.dp

private val IndicatorLeadingSpring: AnimationSpec<Float> = spring(
    dampingRatio = 0.7f,
    stiffness = 700f
)

private val IndicatorTrailingSpring: AnimationSpec<Float> = spring(
    dampingRatio = 0.8f,
    stiffness = 300f
)

private data class NavItemIcons(
    val item: BottomNavItem,
    val outlinedIcon: ImageVector,
    val filledIcon: ImageVector
)

private val navItems = listOf(
    NavItemIcons(
        item = BottomNavItem.Anime,
        outlinedIcon = TablerIcons.Outlined.DeviceTv,
        filledIcon = TablerIcons.Filled.DeviceTv
    ),
    NavItemIcons(
        item = BottomNavItem.Manga,
        outlinedIcon = TablerIcons.Outlined.Book,
        filledIcon = TablerIcons.Filled.Book
    ),
    NavItemIcons(
        item = BottomNavItem.Home,
        outlinedIcon = TablerIcons.Outlined.Home,
        filledIcon = TablerIcons.Filled.Home
    ),
    NavItemIcons(
        item = BottomNavItem.Search,
        outlinedIcon = TablerIcons.Outlined.Search,
        filledIcon = TablerIcons.Outlined.Search
    ),
    NavItemIcons(
        item = BottomNavItem.Profile,
        outlinedIcon = TablerIcons.Outlined.User,
        filledIcon = TablerIcons.Filled.User
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlidingNavigationBar(
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorColor = MaterialTheme.colorScheme.secondaryContainer
    val density = LocalDensity.current
    val halfWidthPx = with(density) { IndicatorWidth.toPx() / 2f }
    val heightPx = with(density) { IndicatorHeight.toPx() }

    var barOrigin by remember { mutableStateOf<Offset?>(null) }
    val iconCenters = remember { mutableStateMapOf<Int, Offset>() }

    val targetCenter = barOrigin?.let { origin ->
        iconCenters[selectedItem.index]?.minus(origin)
    }

    val left = remember { Animatable(0f) }
    val right = remember { Animatable(0f) }
    var isPlaced by remember { mutableStateOf(false) }

    val reduceMotion = LocalReduceMotion.current
    val motion = MaterialTheme.motionScheme
    val leadingSpec: AnimationSpec<Float> = if (reduceMotion) motion.fastSpatialSpec() else IndicatorLeadingSpring
    val trailingSpec: AnimationSpec<Float> = if (reduceMotion) motion.fastSpatialSpec() else IndicatorTrailingSpring

    LaunchedEffect(targetCenter?.x, halfWidthPx) {
        val centerX = targetCenter?.x ?: return@LaunchedEffect
        val targetLeft = centerX - halfWidthPx
        val targetRight = centerX + halfWidthPx

        if (!isPlaced) {
            left.snapTo(targetLeft)
            right.snapTo(targetRight)
            isPlaced = true
            return@LaunchedEffect
        }

        val movingForward = targetRight > right.value
        launch {
            left.animateTo(
                targetValue = targetLeft,
                animationSpec = if (movingForward) trailingSpec else leadingSpec
            )
        }
        launch {
            right.animateTo(
                targetValue = targetRight,
                animationSpec = if (movingForward) leadingSpec else trailingSpec
            )
        }
    }

    Box(
        modifier = modifier
            .background(NavigationBarDefaults.containerColor)
            .onGloballyPositioned { barOrigin = it.positionInRoot() }
            .drawBehind {
                val centerY = targetCenter?.y
                if (isPlaced && centerY != null) {
                    val width = (right.value - left.value).coerceAtLeast(heightPx)
                    val midX = (left.value + right.value) / 2f
                    drawRoundRect(
                        color = indicatorColor,
                        topLeft = Offset(midX - width / 2f, centerY - heightPx / 2f),
                        size = Size(width, heightPx),
                        cornerRadius = CornerRadius(heightPx / 2f)
                    )
                }
            }
    ) {
        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            NavigationBar(containerColor = Color.Transparent) {
                navItems.forEach { navItem ->
                    val isSelected = selectedItem == navItem.item
                    val title = stringResource(navItem.item.titleRes)

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { onItemSelected(navItem.item) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) navItem.filledIcon else navItem.outlinedIcon,
                                contentDescription = title,
                                modifier = Modifier.onGloballyPositioned { coordinates ->
                                    iconCenters[navItem.item.index] = coordinates.positionInRoot() +
                                        Offset(coordinates.size.width / 2f, coordinates.size.height / 2f)
                                }
                            )
                        },
                        label = {
                            Text(text = title)
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                    )
                }
            }
        }
    }
}
