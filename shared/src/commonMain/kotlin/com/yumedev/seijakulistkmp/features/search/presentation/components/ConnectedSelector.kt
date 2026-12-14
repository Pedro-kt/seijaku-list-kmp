package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val SelectorHeight = ButtonDefaults.ExtraSmallContainerHeight
private val OuterCorner = SelectorHeight / 2
private val InnerCorner = 8.dp
private val PressedInnerCorner = 4.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun connectedShapes(isFirst: Boolean, isLast: Boolean): ToggleButtonShapes {
    val start = if (isFirst) OuterCorner else InnerCorner
    val end = if (isLast) OuterCorner else InnerCorner
    val pressedStart = if (isFirst) OuterCorner else PressedInnerCorner
    val pressedEnd = if (isLast) OuterCorner else PressedInnerCorner
    return ToggleButtonShapes(
        shape = RoundedCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end),
        pressedShape = RoundedCornerShape(
            topStart = pressedStart,
            bottomStart = pressedStart,
            topEnd = pressedEnd,
            bottomEnd = pressedEnd
        ),
        checkedShape = RoundedCornerShape(OuterCorner)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> ConnectedSelector(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    groupDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = groupDescription }
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, option ->
            ToggleButton(
                checked = option == selected,
                onCheckedChange = { onSelect(option) },
                modifier = Modifier
                    .weight(1f)
                    .height(SelectorHeight)
                    .semantics { role = Role.RadioButton },
                contentPadding = ButtonDefaults.ExtraSmallContentPadding,
                shapes = connectedShapes(isFirst = index == 0, isLast = index == options.lastIndex)
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
