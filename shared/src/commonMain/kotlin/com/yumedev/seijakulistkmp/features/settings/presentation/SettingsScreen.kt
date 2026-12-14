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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.ui.components.TopBarIconButton
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.utils.getPlatformContext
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
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountFailure
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsEvent
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsUiState
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ConflictResolutionDialog
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ImportResultDialog
import com.yumedev.seijakulistkmp.features.welcome.presentation.WelcomeScreen
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.yumedev.seijakulistkmp.core.review.isStoreListingAvailable
import com.yumedev.seijakulistkmp.core.review.rememberStoreListingOpener
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBar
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
        val storeListingOpener = rememberStoreListingOpener()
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
        val accountDeletedMessage = stringResource(Res.string.delete_account_success)
        val deleteAccountErrorMessage = stringResource(Res.string.delete_account_error)
        val deleteAccountMismatchMessage = stringResource(Res.string.delete_account_user_mismatch)
        val platformContext = getPlatformContext()

        LaunchedEffect(viewModel) {
            viewModel.events.collect { event ->
                when (event) {
                    SettingsEvent.LogoutCompleted -> navigator.popUntilRoot()
                    SettingsEvent.LogoutFailed -> toastManager.showToast(logoutErrorMessage)
                    SettingsEvent.AccountDeleted -> {
                        toastManager.showToast(accountDeletedMessage)
                        navigator.popUntilRoot()
                    }
                    is SettingsEvent.DeleteAccountFailed -> toastManager.showToast(
                        when (event.reason) {
                            DeleteAccountFailure.USER_MISMATCH -> deleteAccountMismatchMessage
                            DeleteAccountFailure.GENERIC -> deleteAccountErrorMessage
                        }
                    )
                    SettingsEvent.ImportCompleted -> toastManager.showToast(importSuccessMessage)
                    is SettingsEvent.ImportFailed -> {
                        toastManager.showToast(importErrorMessage.replace("%1\$s", event.message))
                    }
                    is SettingsEvent.ExportFailed -> {
                        toastManager.showToast(exportErrorMessage.replace("%1\$s", event.message))
                    }
                    is SettingsEvent.ExportReady -> {
                        val successMessage = if (event.mediaType == MediaType.ANIME) {
                            exportAnimeSuccessMessage
                        } else {
                            exportMangaSuccessMessage
                        }
                        val unmatchedMessage = if (event.unmatchedMalCount > 0) {
                            getString(Res.string.export_unmatched_mal, event.unmatchedMalCount)
                        } else {
                            null
                        }
                        fileExporter.exportXmlFile(
                            content = event.xml,
                            fileName = event.fileName,
                            onSuccess = {
                                toastManager.showToast(unmatchedMessage ?: successMessage)
                            },
                            onError = { error ->
                                toastManager.showToast(exportErrorMessage.replace("%1\$s", error))
                            }
                        )
                    }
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
            onHapticsToggle = viewModel::onHapticsToggle,
            // onSyncClick = viewModel::onSyncClick,
            onLoginClick = {
                navigator.push(WelcomeScreen())
            },
            onImportAnimeClick = {
                filePicker.pickXmlFile(
                    onFileSelected = viewModel::onImportAnimeClick,
                    onError = { error ->
                        toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            onImportMangaClick = {
                filePicker.pickXmlFile(
                    onFileSelected = viewModel::onImportMangaClick,
                    onError = { error ->
                        toastManager.showToast(importErrorMessage.replace("%1\$s", error))
                    }
                )
            },
            onExportAnimeClick = viewModel::onExportAnimeClick,
            onExportMangaClick = viewModel::onExportMangaClick,
            // onClearCacheClick = viewModel::onClearCacheClick,
            onAboutClick = viewModel::onAboutClick,
            onRateAppClick = if (isStoreListingAvailable) storeListingOpener else null,
            onAniListClick = viewModel::onAniListClick,
            onLogoutClick = viewModel::onLogoutRequested,
            onDeleteAccountClick = viewModel::onDeleteAccountRequested
        )

        LogoutDialogs(
            logoutState = state.logoutState,
            onConfirm = viewModel::onLogoutConfirmed,
            onRetry = viewModel::onLogoutRetry,
            onForce = viewModel::onLogoutForced,
            onDismiss = viewModel::onLogoutDismissed
        )

        DeleteAccountDialogs(
            state = state.deleteAccountState,
            onConfirm = { viewModel.onDeleteAccountConfirmed(platformContext) },
            onPasswordSubmit = viewModel::onDeleteAccountPasswordSubmitted,
            onDismiss = viewModel::onDeleteAccountDismissed
        )

        state.importProgress?.let { progress ->
            ImportProgressDialog(
                progress = progress,
                onCancel = viewModel::cancelImport
            )
        }

        state.importFailure?.let { failure ->
            ImportFailureDialog(
                failure = failure,
                onRetry = viewModel::retryImport,
                onDismiss = viewModel::dismissImportFailure
            )
        }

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
    onHapticsToggle: (Boolean) -> Unit,
    // onSyncClick: () -> Unit, // TODO: Re-habilitar cuando se implemente AniList OAuth
    onLoginClick: () -> Unit,
    onImportAnimeClick: () -> Unit,
    onImportMangaClick: () -> Unit,
    onExportAnimeClick: () -> Unit,
    onExportMangaClick: () -> Unit,
    // onClearCacheClick: () -> Unit,
    onAboutClick: () -> Unit,
    onRateAppClick: (() -> Unit)?,
    onAniListClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            CollapsingTopBar(
                title = stringResource(Res.string.settings),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    TopBarIconButton(
                        icon = TablerIcons.Outlined.ArrowLeft,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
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
                    onSfwModeToggle = onSfwModeToggle,
                    hapticsEnabled = state.hapticsEnabled,
                    onHapticsToggle = onHapticsToggle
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
                    onAboutClick = onAboutClick,
                    onRateAppClick = onRateAppClick,
                    isExporting = state.isExporting,
                    dataActionsEnabled = !state.isDataOperationInProgress
                )
            }

            item {
                SettingsAccountSection(
                    username = state.username,
                    userHandle = state.userHandle,
                    isLoggedIn = state.isLoggedIn,
                    onLoginClick = onLoginClick,
                    onLogoutClick = onLogoutClick,
                    onDeleteAccountClick = onDeleteAccountClick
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
