package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.util.lerp
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.ui.unit.lerp as lerpTextUnit

object CollapsingTopBarDefaults {
    val CollapsedHeight = 64.dp
    val HorizontalPadding = 16.dp
    val ExpandedTitleBottomPadding = 16.dp
    val IconEdgePadding = 4.dp
    const val ExpandedTitleMaxLines = 2
}

internal object CollapsingTitleMetrics {

    fun fontSize(expanded: TextUnit, collapsed: TextUnit, fraction: Float): TextUnit {
        if (!expanded.isSpecified || !collapsed.isSpecified) return collapsed
        return lerpTextUnit(expanded, collapsed, fraction.coerceIn(0f, 1f))
    }

    fun fontWeight(expanded: FontWeight, collapsed: FontWeight, fraction: Float): FontWeight {
        val f = fraction.coerceIn(0f, 1f)
        val raw = expanded.weight + (collapsed.weight - expanded.weight) * f
        val stepped = ((raw / 100f).roundToInt() * 100).coerceIn(100, 1000)
        return FontWeight(stepped)
    }

    fun containerAlpha(fraction: Float): Float = (fraction * 2f).coerceIn(0f, 1f)

    fun maxLines(fraction: Float, expandedMaxLines: Int = CollapsingTopBarDefaults.ExpandedTitleMaxLines): Int =
        if (fraction < 0.5f) expandedMaxLines.coerceAtLeast(1) else 1

    fun style(expanded: TextStyle, collapsed: TextStyle, fraction: Float): TextStyle = expanded.copy(
        fontSize = fontSize(expanded.fontSize, collapsed.fontSize, fraction),
        lineHeight = fontSize(expanded.lineHeight, collapsed.lineHeight, fraction),
        fontWeight = fontWeight(
            expanded.fontWeight ?: FontWeight.Normal,
            collapsed.fontWeight ?: FontWeight.Normal,
            fraction
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    expandedContainerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    expandedTitleStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    collapsedTitleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    expandedTitleMaxLines: Int = CollapsingTopBarDefaults.ExpandedTitleMaxLines,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
) {
    val state = scrollBehavior.state
    CollapsingTopBar(
        title = title,
        collapsedFraction = state.collapsedFraction,
        modifier = modifier,
        navigationIcon = navigationIcon,
        actions = actions,
        containerColor = containerColor,
        expandedContainerColor = expandedContainerColor,
        contentColor = contentColor,
        expandedTitleStyle = expandedTitleStyle,
        collapsedTitleStyle = collapsedTitleStyle,
        expandedTitleMaxLines = expandedTitleMaxLines,
        windowInsets = windowInsets,
        onCollapseRangeChanged = { rangePx ->
            if (state.heightOffsetLimit != -rangePx) {
                state.heightOffsetLimit = -rangePx
            }
        }
    )
}

@Composable
fun CollapsingTopBar(
    title: String,
    collapsedFraction: Float,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    expandedContainerColor: Color = Color.Transparent,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    expandedTitleStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    collapsedTitleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    expandedTitleMaxLines: Int = CollapsingTopBarDefaults.ExpandedTitleMaxLines,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    onCollapseRangeChanged: ((Float) -> Unit)? = null,
) {
    val fraction = collapsedFraction.coerceIn(0f, 1f)
    val expandedBackground = if (expandedContainerColor.alpha == 0f) {
        containerColor.copy(alpha = 0f)
    } else {
        expandedContainerColor
    }
    val background = lerp(expandedBackground, containerColor, CollapsingTitleMetrics.containerAlpha(fraction))
    val titleStyle = CollapsingTitleMetrics.style(expandedTitleStyle, collapsedTitleStyle, fraction)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fontFamilyResolver = LocalFontFamilyResolver.current

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .background(background)
                .windowInsetsPadding(windowInsets)
                .clipToBounds()
        ) {
            val widthPx = constraints.maxWidth
            val horizontalPaddingPx = with(density) { CollapsingTopBarDefaults.HorizontalPadding.roundToPx() }
            val bottomPaddingPx = with(density) { CollapsingTopBarDefaults.ExpandedTitleBottomPadding.roundToPx() }
            val expandedTitleHeightPx = remember(title, widthPx, expandedTitleStyle, expandedTitleMaxLines, density, fontFamilyResolver) {
                textMeasurer.measure(
                    text = title,
                    style = expandedTitleStyle,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = expandedTitleMaxLines.coerceAtLeast(1),
                    constraints = Constraints(maxWidth = (widthPx - 2 * horizontalPaddingPx).coerceAtLeast(0)),
                    density = density,
                    fontFamilyResolver = fontFamilyResolver
                ).size.height
            }
            val collapseRangePx = expandedTitleHeightPx + bottomPaddingPx

            SideEffect { onCollapseRangeChanged?.invoke(collapseRangePx.toFloat()) }

            Layout(
                contents = listOf<@Composable () -> Unit>(
                    { navigationIcon?.invoke() },
                    {
                        Text(
                            text = title,
                            style = titleStyle,
                            maxLines = CollapsingTitleMetrics.maxLines(fraction, expandedTitleMaxLines),
                            overflow = TextOverflow.Ellipsis,
                            modifier = if (title.isNotBlank()) Modifier.semantics { heading() } else Modifier.clearAndSetSemantics {}
                        )
                    },
                    { Row(verticalAlignment = Alignment.CenterVertically, content = actions) }
                )
            ) { (navigationMeasurables, titleMeasurables, actionMeasurables), layoutConstraints ->
                val width = layoutConstraints.maxWidth
                val collapsedHeight = CollapsingTopBarDefaults.CollapsedHeight.roundToPx()
                val edge = CollapsingTopBarDefaults.IconEdgePadding.roundToPx()
                val rowConstraints = Constraints(maxWidth = width, maxHeight = collapsedHeight)

                val navigation = navigationMeasurables.firstOrNull()?.measure(rowConstraints)
                val actionsPlaceable = actionMeasurables.firstOrNull()?.measure(rowConstraints)
                val navigationWidth = navigation?.width ?: 0
                val actionsWidth = actionsPlaceable?.width ?: 0

                val collapsedStart = if (navigationWidth > 0) edge + navigationWidth + edge else horizontalPaddingPx
                val collapsedEnd = if (actionsWidth > 0) max(horizontalPaddingPx, actionsWidth + 2 * edge) else horizontalPaddingPx
                val titleStart = lerp(horizontalPaddingPx, collapsedStart, fraction)
                val titleEnd = lerp(horizontalPaddingPx, collapsedEnd, fraction)
                val titleMaxWidth = (width - titleStart - titleEnd).coerceAtLeast(0)
                val titlePlaceable = titleMeasurables.first().measure(Constraints(maxWidth = titleMaxWidth))

                val height = collapsedHeight + (collapseRangePx * (1f - fraction)).roundToInt()
                val expandedTitleY = collapsedHeight
                val collapsedTitleY = (collapsedHeight - titlePlaceable.height) / 2

                layout(width, height) {
                    navigation?.placeRelative(edge, (collapsedHeight - navigation.height) / 2)
                    actionsPlaceable?.placeRelative(
                        width - actionsPlaceable.width - edge,
                        (collapsedHeight - actionsPlaceable.height) / 2
                    )
                    titlePlaceable.placeRelative(titleStart, lerp(expandedTitleY, collapsedTitleY, fraction))
                }
            }
        }
    }
}
