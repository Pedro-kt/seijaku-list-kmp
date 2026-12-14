package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Plus
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_add_to_list

@Composable
fun DetailAddToListFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalAppHaptics.current

    ExtendedFloatingActionButton(
        onClick = {
            haptics.confirm()
            onClick()
        },
        icon = {
            Icon(
                imageVector = TablerIcons.Outlined.Plus,
                contentDescription = null
            )
        },
        text = { Text(text = stringResource(Res.string.detail_add_to_list)) },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
    )
}
