package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.*
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*

@Composable
fun SettingsDataSection(
    // lastSyncTime: String?, // TODO: Re-habilitar cuando se implemente AniList OAuth
    // cacheSize: String,
    // onSyncClick: () -> Unit, // TODO: Re-habilitar cuando se implemente AniList OAuth
    onImportAnimeClick: () -> Unit,
    onImportMangaClick: () -> Unit,
    onExportAnimeClick: () -> Unit,
    onExportMangaClick: () -> Unit,
    // onClearCacheClick: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRateAppClick: (() -> Unit)? = null,
    isExporting: Boolean = false,
    dataActionsEnabled: Boolean = true
) {
    val responsive = ResponsiveTheme.values

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        Text(
            text = stringResource(Res.string.settings_data),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        // TODO: Implementar sincronización con AniList OAuth
        // SettingsNavigationItem(
        //     icon = TablerIcons.Outlined.Refresh,
        //     title = stringResource(Res.string.settings_sync_anilist),
        //     description = lastSyncTime?.let {
        //         stringResource(Res.string.settings_sync_anilist_desc, it)
        //     },
        //     onClick = onSyncClick
        // )
        //
        // HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsNavigationItem(
            icon = TablerIcons.Outlined.FileUpload,
            title = stringResource(Res.string.settings_import_anime),
            description = stringResource(Res.string.settings_import_anime_desc),
            onClick = onImportAnimeClick,
            enabled = dataActionsEnabled
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsNavigationItem(
            icon = TablerIcons.Outlined.FileUpload,
            title = stringResource(Res.string.settings_import_manga),
            description = stringResource(Res.string.settings_import_manga_desc),
            onClick = onImportMangaClick,
            enabled = dataActionsEnabled
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsNavigationItem(
            icon = TablerIcons.Outlined.FileDownload,
            title = stringResource(Res.string.settings_export_anime),
            description = stringResource(Res.string.settings_export_anime_desc),
            onClick = onExportAnimeClick,
            enabled = dataActionsEnabled
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsNavigationItem(
            icon = TablerIcons.Outlined.FileDownload,
            title = stringResource(Res.string.settings_export_manga),
            description = stringResource(Res.string.settings_export_manga_desc),
            onClick = onExportMangaClick,
            enabled = dataActionsEnabled
        )

        if (isExporting) {
            Text(
                text = stringResource(Res.string.export_in_progress),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        // SettingsNavigationItem(
        //     icon = TablerIcons.Outlined.Trash,
        //     title = stringResource(Res.string.settings_clear_cache),
        //     description = stringResource(Res.string.settings_clear_cache_desc, cacheSize),
        //     onClick = onClearCacheClick
        // )

        if (onRateAppClick != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

            SettingsNavigationItem(
                icon = TablerIcons.Outlined.Star,
                title = stringResource(Res.string.settings_rate_app),
                description = stringResource(Res.string.settings_rate_app_desc),
                onClick = onRateAppClick
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

        SettingsNavigationItem(
            icon = TablerIcons.Outlined.InfoCircle,
            title = stringResource(Res.string.settings_about),
            description = stringResource(Res.string.settings_about_desc),
            onClick = onAboutClick
        )
    }
}

@Composable
private fun SettingsNavigationItem(
    icon: ImageVector,
    title: String,
    description: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val responsive = ResponsiveTheme.values

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = responsive.verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(responsive.largePadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        Icon(
            imageVector = TablerIcons.Outlined.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}
