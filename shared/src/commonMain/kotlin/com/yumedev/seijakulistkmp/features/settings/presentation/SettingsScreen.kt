package com.yumedev.seijakulistkmp.features.settings.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.core.utils.rememberActivityRecreator
import com.yumedev.seijakulistkmp.core.utils.rememberAppVersion
import com.yumedev.seijakulistkmp.core.utils.rememberFileExporter
import com.yumedev.seijakulistkmp.core.utils.rememberFilePicker
import com.yumedev.seijakulistkmp.core.utils.rememberNotificationPermissionRequester
import com.yumedev.seijakulistkmp.core.utils.rememberToastManager
import com.yumedev.seijakulistkmp.core.utils.rememberUrlOpener
import com.yumedev.seijakulistkmp.features.settings.domain.model.LanguageMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.settings.presentation.components.*
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsEvent
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsUiState
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ConflictResolutionDialog
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ImportResultDialog
import com.yumedev.seijakulistkmp.features.welcome.presentation.WelcomeScreen
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

class SettingsScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<SettingsViewModel>()
        val state by viewModel.state.collectAsState()
        val fileExporter = rememberFileExporter()
        val filePicker = rememberFilePicker()
        val toastManager = rememberToastManager()
        val activityRecreator = rememberActivityRecreator()
        val urlOpener = rememberUrlOpener()
        val notificationPermissionRequester = rememberNotificationPermissionRequester()
        val (appVersion, buildNumber) = rememberAppVersion()

        val exportAnimeSuccessMessage = stringResource(Res.string.settings_export_anime_success)
        val exportMangaSuccessMessage = stringResource(Res.string.settings_export_manga_success)
        val exportErrorMessage = stringResource(Res.string.settings_export_error)
        val importSuccessMessage = stringResource(Res.string.settings_import_success)
        val importErrorMessage = stringResource(Res.string.settings_import_error)
        val permissionDeniedMessage = stringResource(Res.string.settings_notification_permission_denied)
        val logoutErrorMessage = stringResource(Res.string.logout_error)

        LaunchedEffect(viewModel) {
            viewModel.events.collect { event ->
                when (event) {
                    SettingsEvent.LogoutCompleted -> navigator.popUntilRoot()
                    SettingsEvent.LogoutFailed -> toastManager.showToast(logoutErrorMessage)
                }
            }
        }

        SettingsScreenContent(
            onBackClick = { navigator.pop() },
            state = state,
            appVersion = appVersion,
            buildNumber = buildNumber,
            onThemeSelected = viewModel::onThemeSelected,
            onThemeVariantSelected = viewModel::onThemeVariantSelected,
            onLanguageSelected = { languageMode ->
                viewModel.onLanguageSelected(languageMode)
                activityRecreator.recreate()
            },
            onAiringNotificationsToggle = { enabled ->
                if (enabled) {
                    if (notificationPermissionRequester.checkPermissionGranted()) {
                        viewModel.onAiringNotificationsToggle(true)
                    } else {
                        notificationPermissionRequester.requestPermission(
                            onGranted = {
                                viewModel.onAiringNotificationsToggle(true)
                            },
                            onDenied = {
                                toastManager.showToast(permissionDeniedMessage)
                                viewModel.onAiringNotificationsToggle(false)
                            }
                        )
                    }
                } else {
                    viewModel.onAiringNotificationsToggle(false)
                }
            },
            onSfwModeToggle = viewModel::onSfwModeToggle,
            // onSyncClick = viewModel::onSyncClick,
            onLoginClick = {
                navigator.push(WelcomeScreen())
            },
            onImportAnimeClick = {
                filePicker.pickXmlFile(
                    onFileSelected = { xmlContent ->
                        viewModel.onImportAnimeClick(
                            xmlContent = xmlContent,
                            onSuccess = { toastManager.showToast(importSuccessMessage) },
                            onError = { error ->
                                toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                            }
                        )
                    },
                    onError = { error ->
                        toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            onImportMangaClick = {
                filePicker.pickXmlFile(
                    onFileSelected = { xmlContent ->
                        viewModel.onImportMangaClick(
                            xmlContent = xmlContent,
                            onSuccess = { toastManager.showToast(importSuccessMessage) },
                            onError = { error ->
                                toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                            }
                        )
                    },
                    onError = { error ->
                        toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            onExportAnimeClick = {
                viewModel.onExportAnimeClick(
                    onExport = { content, fileName ->
                        fileExporter.exportXmlFile(
                            content = content,
                            fileName = fileName,
                            onSuccess = {
                                toastManager.showToast(exportAnimeSuccessMessage)
                            },
                            onError = { error ->
                                toastManager.showToast(exportErrorMessage.replace("%1\$s", error))
                            }
                        )
                    },
                    onError = { error ->
                        toastManager.showToast(exportErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            onExportMangaClick = {
                viewModel.onExportMangaClick(
                    onExport = { content, fileName ->
                        fileExporter.exportXmlFile(
                            content = content,
                            fileName = fileName,
                            onSuccess = {
                                toastManager.showToast(exportMangaSuccessMessage)
                            },
                            onError = { error ->
                                toastManager.showToast(exportErrorMessage.replace("%1\$s", error))
                            }
                        )
                    },
                    onError = { error ->
                        toastManager.showToast(exportErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            // onClearCacheClick = viewModel::onClearCacheClick,
            onAboutClick = viewModel::onAboutClick,
            onAniListClick = viewModel::onAniListClick,
            onLogoutClick = viewModel::onLogoutRequested
        )

        LogoutDialogs(
            logoutState = state.logoutState,
            onConfirm = viewModel::onLogoutConfirmed,
            onRetry = viewModel::onLogoutRetry,
            onForce = viewModel::onLogoutForced,
            onDismiss = viewModel::onLogoutDismissed
        )

        if (state.showImportResultDialog && state.importResult != null) {
            ImportResultDialog(
                importResult = state.importResult!!,
                onDismiss = viewModel::dismissImportResultDialog,
                onResolveConflicts = viewModel::showConflictResolutionDialog
            )
        }

        if (state.showConflictDialog && state.currentConflicts.isNotEmpty()) {
            ConflictResolutionDialog(
                conflicts = state.currentConflicts,
                onDismiss = viewModel::dismissConflictDialog,
                onResolveAll = viewModel::resolveAllConflicts
            )
        }

        state.pendingExternalUrl?.let { url ->
            AlertDialog(
                onDismissRequest = viewModel::dismissExternalLinkDialog,
                title = {
                    Text(text = stringResource(Res.string.settings_external_link_title))
                },
                text = {
                    Text(text = stringResource(Res.string.settings_external_link_message))
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.dismissExternalLinkDialog()
                            urlOpener.openUrl(url)
                        }
                    ) {
                        Text(stringResource(Res.string.settings_external_link_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissExternalLinkDialog) {
                        Text(stringResource(Res.string.list_cancel))
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    onBackClick: () -> Unit,
    state: SettingsUiState,
    appVersion: String,
    buildNumber: String,
    onThemeSelected: (ThemeMode) -> Unit,
    onThemeVariantSelected: (ThemeVariant) -> Unit,
    onLanguageSelected: (LanguageMode) -> Unit,
    onAiringNotificationsToggle: (Boolean) -> Unit,
    onSfwModeToggle: (Boolean) -> Unit,
    // onSyncClick: () -> Unit, // TODO: Re-habilitar cuando se implemente AniList OAuth
    onLoginClick: () -> Unit,
    onImportAnimeClick: () -> Unit,
    onImportMangaClick: () -> Unit,
    onExportAnimeClick: () -> Unit,
    onExportMangaClick: () -> Unit,
    // onClearCacheClick: () -> Unit,
    onAboutClick: () -> Unit,
    onAniListClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings),
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = TablerIcons.Outlined.ArrowLeft,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        val responsive = ResponsiveTheme.values

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(vertical = responsive.largePadding),
            verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
        ) {
            item {
                SettingsAppearanceSection(
                    selectedTheme = state.selectedTheme,
                    selectedThemeVariant = state.selectedThemeVariant,
                    selectedLanguage = state.selectedLanguage,
                    onThemeSelected = onThemeSelected,
                    onThemeVariantSelected = onThemeVariantSelected,
                    onLanguageSelected = onLanguageSelected
                )
            }

            item {
                SettingsContentSection(
                    airingNotificationsEnabled = state.airingNotificationsEnabled,
                    sfwModeEnabled = state.sfwModeEnabled,
                    onAiringNotificationsToggle = onAiringNotificationsToggle,
                    onSfwModeToggle = onSfwModeToggle
                )
            }

            item {
                SettingsDataSection(
                    // lastSyncTime = state.lastSyncTime,
                    // cacheSize = state.cacheSize,
                    // onSyncClick = onSyncClick,
                    onImportAnimeClick = onImportAnimeClick,
                    onImportMangaClick = onImportMangaClick,
                    onExportAnimeClick = onExportAnimeClick,
                    onExportMangaClick = onExportMangaClick,
                    // onClearCacheClick = onClearCacheClick,
                    onAboutClick = onAboutClick
                )
            }

            item {
                SettingsAccountSection(
                    username = state.username,
                    userHandle = state.userHandle,
                    isLoggedIn = state.isLoggedIn,
                    onLoginClick = onLoginClick,
                    onLogoutClick = onLogoutClick
                )
            }

            item {
                SettingsFooter(
                    appVersion = appVersion,
                    buildNumber = buildNumber,
                    onAniListClick = onAniListClick
                )
            }
        }
    }
}
