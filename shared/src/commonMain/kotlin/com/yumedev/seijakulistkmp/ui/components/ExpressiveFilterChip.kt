package com.yumedev.seijakulistkmp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check

@Composable
fun ExpressiveFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    showSelectedCheck: Boolean = true,
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(),
    border: BorderStroke? = FilterChipDefaults.filterChipBorder(enabled = enabled, selected = selected),
    interactionSource: MutableInteractionSource? = null,
) {
    val motion = MaterialTheme.motionScheme
    val haptics = LocalAppHaptics.current
    val cornerRadius by animateDpAsState(
        targetValue = if (selected) 50.dp else 8.dp,
        animationSpec = motion.defaultSpatialSpec(),
        label = "chipCornerRadius"
    )

    val resolvedLeadingIcon: @Composable (() -> Unit)? = leadingIcon
        ?: if (showSelectedCheck) {
            { SelectedCheck(selected = selected) }
        } else {
            null
        }

    FilterChip(
        selected = selected,
        onClick = {
            haptics.toggle(!selected)
            onClick()
        },
        label = label,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = resolvedLeadingIcon,
        trailingIcon = trailingIcon,
        shape = SmoothCornerShape(cornerRadius),
        colors = colors,
        border = border,
        interactionSource = interactionSource
    )
}

@Composable
private fun SelectedCheck(selected: Boolean) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = selected,
        enter = expandHorizontally(
            animationSpec = motion.defaultSpatialSpec(),
            expandFrom = Alignment.Start
        ) + scaleIn(
            animationSpec = motion.defaultSpatialSpec(),
            initialScale = 0.8f
        ) + fadeIn(animationSpec = motion.fastEffectsSpec()),
        exit = shrinkHorizontally(
            animationSpec = motion.fastSpatialSpec(),
            shrinkTowards = Alignment.Start
        ) + scaleOut(
            animationSpec = motion.fastSpatialSpec(),
            targetScale = 0.8f
        ) + fadeOut(animationSpec = motion.fastEffectsSpec())
    ) {
        Icon(
            imageVector = TablerIcons.Outlined.Check,
            contentDescription = null,
            modifier = Modifier.size(FilterChipDefaults.IconSize)
        )
    }
}
