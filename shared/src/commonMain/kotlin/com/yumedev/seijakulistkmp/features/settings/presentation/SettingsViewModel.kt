package com.yumedev.seijakulistkmp.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsEvents
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsParams
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsUserProperties
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.notification.AiringNotificationScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.model.LogoutResult
import com.yumedev.seijakulistkmp.features.auth.domain.model.ReauthMethod
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.DeleteAccountUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.ReauthenticateUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.LogoutUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteEpisodesWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteMediaWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.SyncProfileWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.model.LanguageMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetAiringNotificationsUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetLanguageModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetHapticsEnabledUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetSfwModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeVariantUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetAiringNotificationsUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetLanguageModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetHapticsEnabledUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetSfwModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetThemeModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetThemeVariantUseCase
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountFailure
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountPasswordError
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountUiState
import com.yumedev.seijakulistkmp.features.settings.presentation.model.LogoutUiState
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsEvent
import com.yumedev.seijakulistkmp.features.settings.presentation.model.SettingsUiState
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ConflictResolution
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportConflict
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportFailure
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ExportToMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ImportFromMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveAllImportConflictsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveImportConflictUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SyncMediaListWithFirestoreUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val getThemeModeUseCase: GetThemeModeUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase,
    private val getThemeVariantUseCase: GetThemeVariantUseCase,
    private val setThemeVariantUseCase: SetThemeVariantUseCase,
    private val getLanguageModeUseCase: GetLanguageModeUseCase,
    private val setLanguageModeUseCase: SetLanguageModeUseCase,
    private val getSfwModeUseCase: GetSfwModeUseCase,
    private val setSfwModeUseCase: SetSfwModeUseCase,
    private val getAiringNotificationsUseCase: GetAiringNotificationsUseCase,
    private val setAiringNotificationsUseCase: SetAiringNotificationsUseCase,
    private val airingNotificationScheduler: AiringNotificationScheduler,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val exportToMALUseCase: ExportToMALUseCase,
    private val importFromMALUseCase: ImportFromMALUseCase,
    private val resolveImportConflictUseCase: ResolveImportConflictUseCase,
    private val resolveAllImportConflictsUseCase: ResolveAllImportConflictsUseCase,
    private val syncProfileWithFirestoreUseCase: SyncProfileWithFirestoreUseCase,
    private val syncMediaListWithFirestoreUseCase: SyncMediaListWithFirestoreUseCase,
    private val syncFavoriteEpisodesWithFirestoreUseCase: SyncFavoriteEpisodesWithFirestoreUseCase,
    private val analyticsManager: AnalyticsManager,
    private val reauthenticateUseCase: ReauthenticateUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val getHapticsEnabledUseCase: GetHapticsEnabledUseCase,
    private val setHapticsEnabledUseCase: SetHapticsEnabledUseCase,
    private val syncFavoriteMediaWithFirestoreUseCase: SyncFavoriteMediaWithFirestoreUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    private var importJob: Job? = null
    private var lastImportXml: String? = null
    private var lastImportType: MediaType? = null

    init {
        observeThemeMode()
        observeThemeVariant()
        observeLanguageMode()
        observeSfwMode()
        observeAiringNotifications()
        observeHapticsEnabled()
        observeCurrentProfile()
        observeAuthUser()
    }

    private fun observeThemeMode() {
        viewModelScope.launch {
            getThemeModeUseCase().collect { themeMode ->
                _state.update { it.copy(selectedTheme = themeMode) }
            }
        }
    }

    private fun observeThemeVariant() {
        viewModelScope.launch {
            getThemeVariantUseCase().collect { themeVariant ->
                _state.update { it.copy(selectedThemeVariant = themeVariant) }
            }
        }
    }

    private fun observeLanguageMode() {
        viewModelScope.launch {
            getLanguageModeUseCase().collect { languageMode ->
                _state.update { it.copy(selectedLanguage = languageMode) }
            }
        }
    }

    private fun observeSfwMode() {
        viewModelScope.launch {
            getSfwModeUseCase().collect { sfwEnabled ->
                _state.update { it.copy(sfwModeEnabled = sfwEnabled) }
            }
        }
    }

    private fun observeAiringNotifications() {
        viewModelScope.launch {
            getAiringNotificationsUseCase().collect { enabled ->
                _state.update { it.copy(airingNotificationsEnabled = enabled) }
            }
        }
    }

    private fun observeHapticsEnabled() {
        viewModelScope.launch {
            getHapticsEnabledUseCase().collect { enabled ->
                _state.update { it.copy(hapticsEnabled = enabled) }
            }
        }
    }

    private fun observeCurrentProfile() {
        viewModelScope.launch {
            getCurrentProfileUseCase().collect { profile ->
                _state.update { currentState ->
                    currentState.copy(
                        username = profile?.name.orEmpty()
                    )
                }
            }
        }
    }

    private fun observeAuthUser() {
        viewModelScope.launch {
            getCurrentUserUseCase().collect { authUser ->
                _state.update { currentState ->
                    if (authUser != null) {
                        currentState.copy(
                            userHandle = authUser.email ?: authUser.displayName ?: "User",
                            isLoggedIn = !authUser.isAnonymous
                        )
                    } else {
                        currentState.copy(
                            userHandle = "Local",
                            isLoggedIn = false
                        )
                    }
                }
            }
        }
    }

    fun onThemeSelected(themeMode: ThemeMode) {
        viewModelScope.launch {
            setThemeModeUseCase(themeMode)
            analyticsManager.logEvent(AnalyticsEvents.THEME_CHANGED, mapOf(
                AnalyticsParams.THEME to themeMode.name
            ))
            analyticsManager.setUserProperty(AnalyticsUserProperties.THEME_MODE, themeMode.name)
        }
    }

    fun onThemeVariantSelected(themeVariant: ThemeVariant) {
        viewModelScope.launch {
            setThemeVariantUseCase(themeVariant)
            analyticsManager.logEvent(AnalyticsEvents.THEME_VARIANT_CHANGED, mapOf(
                AnalyticsParams.THEME_VARIANT to themeVariant.name
            ))
            analyticsManager.setUserProperty(AnalyticsUserProperties.THEME_VARIANT, themeVariant.name)
        }
    }

    fun onLanguageSelected(languageMode: LanguageMode) {
        viewModelScope.launch {
            setLanguageModeUseCase(languageMode)
            analyticsManager.logEvent(AnalyticsEvents.LANGUAGE_CHANGED, mapOf(
                AnalyticsParams.LANGUAGE to languageMode.name
            ))
            analyticsManager.setUserProperty(AnalyticsUserProperties.LANGUAGE, languageMode.name)
        }
    }

    fun onAiringNotificationsToggle(enabled: Boolean) {
        viewModelScope.launch {
            setAiringNotificationsUseCase(enabled)

            if (enabled) {
                airingNotificationScheduler.startPeriodicSync()
                analyticsManager.logEvent(AnalyticsEvents.ENABLE_NOTIFICATIONS)
            } else {
                airingNotificationScheduler.cancelAll()
                analyticsManager.logEvent(AnalyticsEvents.DISABLE_NOTIFICATIONS)
            }

            analyticsManager.setUserProperty(
                AnalyticsUserProperties.NOTIFICATIONS_ENABLED,
                enabled.toString()
            )
        }
    }

    fun onHapticsToggle(enabled: Boolean) {
        viewModelScope.launch {
            setHapticsEnabledUseCase(enabled)
        }
    }

    fun onSfwModeToggle(enabled: Boolean) {
        viewModelScope.launch {
            setSfwModeUseCase(enabled)
        }
    }

    fun onSyncClick() {
        viewModelScope.launch {
            val user = getCurrentUserUseCase().first()
            if (user == null) {
                return@launch
            }

            _state.update { it.copy(isSyncing = true) }

            try {
                syncProfileWithFirestoreUseCase()
                syncMediaListWithFirestoreUseCase()
                syncFavoriteEpisodesWithFirestoreUseCase()
                syncFavoriteMediaWithFirestoreUseCase()

                _state.update { it.copy(
                    isSyncing = false,
                    syncMessage = "Sync completed successfully"
                )}
            } catch (e: Exception) {
                _state.update { it.copy(
                    isSyncing = false,
                    syncMessage = "Sync failed: ${e.message}"
                )}
            }
        }
    }

    fun onClearCacheClick() {
        _state.update { it.copy(clearCacheMessage = "Cache clearing is not yet implemented. Use app settings to clear app data.") }
    }

    fun dismissSyncMessage() {
        _state.update { it.copy(syncMessage = null) }
    }

    fun dismissClearCacheMessage() {
        _state.update { it.copy(clearCacheMessage = null) }
    }

    fun onAboutClick() {
        _state.update { it.copy(pendingExternalUrl = "https://daffdev.vercel.app/privacy") }
    }

    fun onAniListClick() {
        _state.update { it.copy(pendingExternalUrl = "https://anilist.co/") }
    }

    fun dismissExternalLinkDialog() {
        _state.update { it.copy(pendingExternalUrl = null) }
    }

    fun onLogoutRequested() {
        if (_state.value.logoutState != LogoutUiState.Idle) return
        if (_state.value.deleteAccountState != DeleteAccountUiState.Idle) return
        _state.update { it.copy(logoutState = LogoutUiState.Confirming) }
    }

    fun onLogoutConfirmed() {
        performLogout(force = false)
    }

    fun onLogoutRetry() {
        performLogout(force = false)
    }

    fun onLogoutForced() {
        performLogout(force = true)
    }

    fun onLogoutDismissed() {
        if (_state.value.logoutState == LogoutUiState.InProgress) return
        _state.update { it.copy(logoutState = LogoutUiState.Idle) }
    }

    private fun performLogout(force: Boolean) {
        if (_state.value.logoutState == LogoutUiState.InProgress) return
        _state.update { it.copy(logoutState = LogoutUiState.InProgress) }

        viewModelScope.launch {
            when (val result = logoutUseCase(force)) {
                is Result.Success -> when (val logoutResult = result.data) {
                    LogoutResult.Success -> {
                        analyticsManager.logEvent(AnalyticsEvents.LOGOUT)
                        analyticsManager.setUserId(null)
                        _state.update { it.copy(logoutState = LogoutUiState.Idle) }
                        _events.send(SettingsEvent.LogoutCompleted)
                    }
                    is LogoutResult.PendingChanges -> {
                        _state.update {
                            it.copy(logoutState = LogoutUiState.PendingChanges(logoutResult.count))
                        }
                    }
                }
                is Result.Failure -> {
                    _state.update { it.copy(logoutState = LogoutUiState.Idle) }
                    _events.send(SettingsEvent.LogoutFailed)
                }
            }
        }
    }

    fun onDeleteAccountRequested() {
        if (_state.value.deleteAccountState != DeleteAccountUiState.Idle) return
        if (_state.value.logoutState != LogoutUiState.Idle) return
        if (isDataOperationRunning()) return
        _state.update { it.copy(deleteAccountState = DeleteAccountUiState.Confirming) }
    }

    fun onDeleteAccountConfirmed(activityContext: Any?) {
        if (_state.value.deleteAccountState != DeleteAccountUiState.Confirming) return
        _state.update { it.copy(deleteAccountState = DeleteAccountUiState.VerifyingIdentity) }

        viewModelScope.launch {
            when (reauthenticateUseCase.requiredMethod()) {
                ReauthMethod.PASSWORD -> _state.update {
                    it.copy(deleteAccountState = DeleteAccountUiState.PasswordRequired())
                }
                ReauthMethod.GOOGLE -> handleReauthResult(
                    result = reauthenticateUseCase.withGoogle(activityContext),
                    fromPassword = false
                )
                null -> failDeleteAccount(DeleteAccountFailure.GENERIC)
            }
        }
    }

    fun onDeleteAccountPasswordSubmitted(password: String) {
        val current = _state.value.deleteAccountState as? DeleteAccountUiState.PasswordRequired ?: return
        if (current.isVerifying) return
        _state.update {
            it.copy(deleteAccountState = DeleteAccountUiState.PasswordRequired(isVerifying = true))
        }

        viewModelScope.launch {
            handleReauthResult(
                result = reauthenticateUseCase.withPassword(password),
                fromPassword = true
            )
        }
    }

    fun onDeleteAccountDismissed() {
        when (val current = _state.value.deleteAccountState) {
            DeleteAccountUiState.InProgress, DeleteAccountUiState.VerifyingIdentity -> return
            is DeleteAccountUiState.PasswordRequired -> if (current.isVerifying) return
            else -> Unit
        }
        _state.update { it.copy(deleteAccountState = DeleteAccountUiState.Idle) }
    }

    private suspend fun handleReauthResult(result: Result<Unit>, fromPassword: Boolean) {
        when (result) {
            is Result.Success -> performDeleteAccount()
            is Result.Failure -> when (result.exception) {
                is AuthError.WrongPassword -> if (fromPassword) {
                    showPasswordError(DeleteAccountPasswordError.WRONG_PASSWORD)
                } else {
                    failDeleteAccount(DeleteAccountFailure.GENERIC)
                }
                is AuthError.TooManyRequests -> if (fromPassword) {
                    showPasswordError(DeleteAccountPasswordError.TOO_MANY_REQUESTS)
                } else {
                    failDeleteAccount(DeleteAccountFailure.GENERIC)
                }
                is AuthError.GoogleSignInCancelled -> _state.update {
                    it.copy(deleteAccountState = DeleteAccountUiState.Idle)
                }
                is AuthError.UserMismatch -> failDeleteAccount(DeleteAccountFailure.USER_MISMATCH)
                else -> failDeleteAccount(DeleteAccountFailure.GENERIC)
            }
        }
    }

    private fun showPasswordError(error: DeleteAccountPasswordError) {
        _state.update {
            it.copy(deleteAccountState = DeleteAccountUiState.PasswordRequired(error = error))
        }
    }

    private suspend fun performDeleteAccount() {
        _state.update { it.copy(deleteAccountState = DeleteAccountUiState.InProgress) }

        when (deleteAccountUseCase()) {
            is Result.Success -> {
                analyticsManager.logEvent(AnalyticsEvents.DELETE_ACCOUNT)
                analyticsManager.setUserId(null)
                _state.update { it.copy(deleteAccountState = DeleteAccountUiState.Idle) }
                _events.send(SettingsEvent.AccountDeleted)
            }
            is Result.Failure -> failDeleteAccount(DeleteAccountFailure.GENERIC)
        }
    }

    private suspend fun failDeleteAccount(reason: DeleteAccountFailure) {
        _state.update { it.copy(deleteAccountState = DeleteAccountUiState.Idle) }
        _events.send(SettingsEvent.DeleteAccountFailed(reason))
    }

    fun onExportAnimeClick() {
        startExport(MediaType.ANIME, "animelist.xml")
    }

    fun onExportMangaClick() {
        startExport(MediaType.MANGA, "mangalist.xml")
    }

    private fun startExport(mediaType: MediaType, fileName: String) {
        if (isDataOperationRunning()) return
        _state.update { it.copy(isExporting = true) }

        viewModelScope.launch {
            when (val result = exportToMALUseCase(mediaType)) {
                is Result.Success -> {
                    _state.update { it.copy(isExporting = false) }
                    _events.send(
                        SettingsEvent.ExportReady(
                            xml = result.data.xml,
                            fileName = fileName,
                            mediaType = mediaType,
                            unmatchedMalCount = result.data.unmatchedMalCount
                        )
                    )
                }
                is Result.Failure -> {
                    _state.update { it.copy(isExporting = false) }
                    _events.send(SettingsEvent.ExportFailed(result.exception.message.orEmpty()))
                }
            }
        }
    }

    fun onImportAnimeClick(xmlContent: String) {
        startImport(xmlContent, MediaType.ANIME)
    }

    fun onImportMangaClick(xmlContent: String) {
        startImport(xmlContent, MediaType.MANGA)
    }

    fun retryImport() {
        val xml = lastImportXml ?: return
        val type = lastImportType ?: return
        _state.update { it.copy(importFailure = null) }
        startImport(xml, type)
    }

    fun dismissImportFailure() {
        clearLastImport()
        _state.update { it.copy(importFailure = null) }
    }

    fun cancelImport() {
        if (_state.value.importProgress !is ImportProgress.Resolving) return
        importJob?.cancel()
        importJob = null
        clearLastImport()
        _state.update { it.copy(importProgress = null) }
    }

    private fun startImport(xmlContent: String, mediaType: MediaType) {
        if (isDataOperationRunning()) return
        lastImportXml = xmlContent
        lastImportType = mediaType
        _state.update {
            it.copy(
                importProgress = ImportProgress.Resolving(done = 0, total = 0),
                importFailure = null
            )
        }

        importJob = viewModelScope.launch {
            val result = importFromMALUseCase(xmlContent, mediaType) { progress ->
                if (currentCoroutineContext().isActive) {
                    _state.update { it.copy(importProgress = progress) }
                }
            }
            importJob = null
            when (result) {
                is Result.Success -> {
                    clearLastImport()
                    _state.update {
                        it.copy(
                            importProgress = null,
                            importResult = result.data,
                            showImportResultDialog = true,
                            currentConflicts = result.data.conflicts
                        )
                    }
                    _events.send(SettingsEvent.ImportCompleted)
                }
                is Result.Failure -> handleImportFailure(result.exception)
            }
        }
    }

    private suspend fun handleImportFailure(exception: Throwable) {
        when (exception) {
            is ImportFailure.NoConnection, is ImportFailure.AniListUnavailable -> {
                _state.update {
                    it.copy(
                        importProgress = null,
                        importFailure = exception as ImportFailure
                    )
                }
            }
            else -> {
                clearLastImport()
                _state.update { it.copy(importProgress = null) }
                _events.send(SettingsEvent.ImportFailed(exception.message.orEmpty()))
            }
        }
    }

    private fun clearLastImport() {
        lastImportXml = null
        lastImportType = null
    }

    private fun isDataOperationRunning(): Boolean {
        val current = _state.value
        return current.importProgress != null || current.isExporting || importJob?.isActive == true
    }

    fun dismissImportResultDialog() {
        _state.update {
            it.copy(
                showImportResultDialog = false,
                importResult = null
            )
        }
    }

    fun showConflictResolutionDialog() {
        _state.update {
            it.copy(
                showImportResultDialog = false,
                showConflictDialog = true
            )
        }
    }

    fun dismissConflictDialog() {
        _state.update {
            it.copy(
                showConflictDialog = false,
                currentConflicts = emptyList()
            )
        }
    }

    fun resolveConflict(conflict: ImportConflict, resolution: ConflictResolution) {
        viewModelScope.launch {
            resolveImportConflictUseCase(conflict, resolution)
                .onSuccess {
                    _state.update {
                        it.copy(
                            currentConflicts = it.currentConflicts.filter { c -> c != conflict }
                        )
                    }

                    if (_state.value.currentConflicts.isEmpty()) {
                        dismissConflictDialog()
                    }
                }
                .onFailure {
                    // Handle error
                }
        }
    }

    fun resolveAllConflicts(resolution: ConflictResolution) {
        viewModelScope.launch {
            resolveAllImportConflictsUseCase(_state.value.currentConflicts, resolution)
                .onSuccess {
                    _state.update {
                        it.copy(
                            currentConflicts = emptyList(),
                            showConflictDialog = false
                        )
                    }
                }
                .onFailure {
                    // Handle error
                }
        }
    }
}
