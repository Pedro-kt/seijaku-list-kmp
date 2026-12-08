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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.search.presentation.model.MoodFilter
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource

private data class MoodColors(val container: Color, val content: Color, val accent: Color, val onAccent: Color)

@Composable
private fun moodColors(index: Int): MoodColors {
    val scheme = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> MoodColors(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary, scheme.onPrimary)
        1 -> MoodColors(scheme.secondaryContainer, scheme.onSecondaryContainer, scheme.secondary, scheme.onSecondary)
        else -> MoodColors(scheme.tertiaryContainer, scheme.onTertiaryContainer, scheme.tertiary, scheme.onTertiary)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun MoodFilter.shapes(): Pair<RoundedPolygon, RoundedPolygon> = when (this) {
    MoodFilter.CRY -> MaterialShapes.Cookie9Sided to MaterialShapes.Puffy
    MoodFilter.ADRENALINE -> MaterialShapes.Sunny to MaterialShapes.Burst
    MoodFilter.CALM -> MaterialShapes.Clover4Leaf to MaterialShapes.Clover8Leaf
    MoodFilter.LAUGH -> MaterialShapes.Cookie6Sided to MaterialShapes.SoftBurst
    MoodFilter.MIND_BREAKING -> MaterialShapes.Gem to MaterialShapes.SoftBoom
    MoodFilter.MARATHON -> MaterialShapes.Flower to MaterialShapes.Cookie12Sided
}

private class MorphShape(
    private val morph: Morph,
    private val progress: Float
) : Shape {
    private val matrix = Matrix()

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        matrix.reset()
        matrix.scale(size.width, size.height)
        val path = morph.toPath(progress = progress)
        path.transform(matrix)
        return Outline.Generic(path)
    }
}

@Composable
fun MoodCards(
    moods: List<MoodFilter>,
    onMoodClick: (MoodFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        moods.chunked(2).forEachIndexed { rowIndex, rowMoods ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                rowMoods.forEachIndexed { columnIndex, mood ->
                    MoodCard(
                        mood = mood,
                        colors = moodColors(rowIndex * 2 + columnIndex),
                        onClick = { onMoodClick(mood) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowMoods.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MoodCard(
    mood: MoodFilter,
    colors: MoodColors,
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
    val iconRotation by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 20f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)
    )
    val morphProgress by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)
    )
    val morph = remember(mood) {
        val (start, end) = mood.shapes()
        Morph(start, end)
    }
    val iconShape = remember(morph, morphProgress) { MorphShape(morph, morphProgress.coerceIn(0f, 1f)) }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.container,
        contentColor = colors.content,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 120.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics(mergeDescendants = true) { role = Role.Button }
    ) {
        Column(
            modifier = Modifier.padding(responsive.largePadding),
            verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .rotate(iconRotation),
                    shape = iconShape,
                    color = colors.accent
                ) {}
                Icon(
                    imageVector = mood.icon,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = stringResource(mood.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(mood.descriptionRes),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
