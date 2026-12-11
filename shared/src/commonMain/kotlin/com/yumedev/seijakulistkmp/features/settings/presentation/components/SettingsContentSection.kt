package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.haptics.supportsHaptics
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*

@Composable
fun SettingsContentSection(
    airingNotificationsEnabled: Boolean,
    sfwModeEnabled: Boolean,
    onAiringNotificationsToggle: (Boolean) -> Unit,
    onSfwModeToggle: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        Text(
            text = stringResource(Res.string.settings_content),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        SettingsSwitchItem(
            title = stringResource(Res.string.settings_airing_notifications),
            description = stringResource(Res.string.settings_airing_notifications_desc),
            checked = airingNotificationsEnabled,
            onCheckedChange = onAiringNotificationsToggle
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsSwitchItem(
            title = stringResource(Res.string.settings_sfw_mode),
            description = stringResource(Res.string.settings_sfw_mode_desc),
            checked = sfwModeEnabled,
            onCheckedChange = onSfwModeToggle
        )

        if (supportsHaptics) {
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

            SettingsSwitchItem(
                title = stringResource(Res.string.settings_haptics),
                description = stringResource(Res.string.settings_haptics_desc),
                checked = hapticsEnabled,
                onCheckedChange = onHapticsToggle
            )
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
