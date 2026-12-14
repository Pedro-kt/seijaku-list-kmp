package com.yumedev.seijakulistkmp.features.search.presentation.components

import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.search.presentation.model.Genre
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val HIGHLIGHT_INTERVAL_MILLIS = 3_000L
private const val HIGHLIGHT_DURATION_MILLIS = 1_400L
private val ChipCornerRadius = 8.dp
private val ChipPillRadius = 16.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GenreChips(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val reduceMotion = LocalReduceMotion.current
    var highlighted by remember { mutableStateOf<Genre?>(null) }

    LaunchedEffect(genres, reduceMotion) {
        if (reduceMotion || genres.size < 2) return@LaunchedEffect
        var previous: Genre? = null
        while (true) {
            delay(HIGHLIGHT_INTERVAL_MILLIS)
            val next = genres.filter { it != previous }.random(Random.Default)
            previous = next
            highlighted = next
            delay(HIGHLIGHT_DURATION_MILLIS)
            highlighted = null
        }
    }

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing),
        verticalArrangement = Arrangement.spacedBy(responsive.smallPadding / 2)
    ) {
        genres.forEach { genre ->
            GenreChip(
                genre = genre,
                isHighlighted = genre == highlighted,
                onClick = { onGenreClick(genre) }
            )
        }
    }
}

@Composable
private fun GenreChip(
    genre: Genre,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val active = isHighlighted || isPressed
    val bouncy = motion.defaultSpatialSpec<Float>()

    val cornerRadius by animateDpAsState(
        targetValue = if (active) ChipPillRadius else ChipCornerRadius,
        animationSpec = motion.defaultSpatialSpec()
    )
    val containerColor by animateColorAsState(
        targetValue = if (active) scheme.secondaryContainer else scheme.surface,
        animationSpec = motion.defaultEffectsSpec()
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
        animationSpec = motion.defaultEffectsSpec()
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) scheme.secondaryContainer else scheme.outline,
        animationSpec = motion.defaultEffectsSpec()
    )
    val scale by animateFloatAsState(targetValue = if (active) 1.06f else 1f, animationSpec = bouncy)
    val iconRotation by animateFloatAsState(targetValue = if (active) -15f else 0f, animationSpec = bouncy)

    AssistChip(
        onClick = onClick,
        label = { Text(genre.toLabel()) },
        leadingIcon = {
            Icon(
                imageVector = genre.icon,
                contentDescription = null,
                modifier = Modifier
                    .size(AssistChipDefaults.IconSize)
                    .rotate(iconRotation)
            )
        },
        shape = SmoothCornerShape(cornerRadius),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = containerColor,
            labelColor = contentColor,
            leadingIconContentColor = contentColor
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = borderColor
        ),
        interactionSource = interactionSource,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    )
}
