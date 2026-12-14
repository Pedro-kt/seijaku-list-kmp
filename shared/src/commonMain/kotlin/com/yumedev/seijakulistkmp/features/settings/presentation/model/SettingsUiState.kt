package com.yumedev.seijakulistkmp.features.settings.presentation.model

import com.yumedev.seijakulistkmp.features.settings.domain.model.LanguageMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportFailure
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult

data class SettingsUiState(
    val selectedTheme: ThemeMode = ThemeMode.SYSTEM,
    val selectedThemeVariant: ThemeVariant = ThemeVariant.SUMI,
    val selectedLanguage: LanguageMode = LanguageMode.SYSTEM,
    val airingNotificationsEnabled: Boolean = false,
    val sfwModeEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val lastSyncTime: String? = null,
    val cacheSize: String = "0 MB",
    val username: String = "",
    val userHandle: String = "",
    val isLoggedIn: Boolean = false,
    val importProgress: ImportProgress? = null,
    val isExporting: Boolean = false,
    val importFailure: ImportFailure? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val clearCacheMessage: String? = null,
    val importResult: ImportResult? = null,
    val showImportResultDialog: Boolean = false,
    val showConflictDialog: Boolean = false,
    val currentConflicts: List<ImportConflict> = emptyList(),
    val pendingExternalUrl: String? = null,
    val logoutState: LogoutUiState = LogoutUiState.Idle,
    val deleteAccountState: DeleteAccountUiState = DeleteAccountUiState.Idle
) {
    val isDataOperationInProgress: Boolean get() = importProgress != null || isExporting
}
