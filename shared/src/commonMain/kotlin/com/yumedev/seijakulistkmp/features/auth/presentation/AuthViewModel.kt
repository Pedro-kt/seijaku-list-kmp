package com.yumedev.seijakulistkmp.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsEvents
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.SyncAchievementsWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.model.AuthError
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.*
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteEpisodesWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.SyncProfileWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SyncMediaListWithFirestoreUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(
    private val loginWithEmail: LoginWithEmailUseCase,
    private val registerWithEmail: RegisterWithEmailUseCase,
    private val loginWithGoogle: LoginWithGoogleUseCase,
    private val logout: LogoutUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val isAuthenticated: IsAuthenticatedUseCase,
    private val sendPasswordReset: SendPasswordResetUseCase,
    private val syncProfileWithFirestore: SyncProfileWithFirestoreUseCase,
    private val syncMediaListWithFirestore: SyncMediaListWithFirestoreUseCase,
    private val syncFavoriteEpisodesWithFirestore: SyncFavoriteEpisodesWithFirestoreUseCase,
    private val syncAchievementsWithFirestore: SyncAchievementsWithFirestoreUseCase,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthState())
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    private val _events = Channel<AuthEvent>()
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            getCurrentUser().collect { user ->
                _uiState.update { it.copy(currentUser = user) }
            }
        }

        viewModelScope.launch {
            isAuthenticated().collect { authenticated ->
                _uiState.update { it.copy(isAuthenticated = authenticated) }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update {
            it.copy(
                name = name,
                nameError = validateName(name)
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = validateEmail(email)
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = validatePassword(password)
            )
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update {
            it.copy(
                confirmPassword = confirmPassword,
                confirmPasswordError = validateConfirmPassword(_uiState.value.password, confirmPassword)
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    fun onAcceptTermsChange(accepted: Boolean) {
        _uiState.update { it.copy(acceptTerms = accepted) }
    }

    fun onLogin() {
        val state = _uiState.value

        if (!state.isLoginFormValid) {
            _uiState.update {
                it.copy(
                    emailError = validateEmail(state.email),
                    passwordError = validatePassword(state.password)
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = loginWithEmail(state.email, state.password)) {
                is Result.Success -> {
                    var syncErrors = 0

                    try {
                        syncProfileWithFirestore()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "login_sync",
                            "sync_type" to "profile"
                        ))
                    }

                    try {
                        syncMediaListWithFirestore()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "login_sync",
                            "sync_type" to "media_list"
                        ))
                    }

                    try {
                        syncFavoriteEpisodesWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "login_sync",
                            "sync_type" to "favorite_episodes"
                        ))
                    }

                    try {
                        syncAchievementsWithFirestore()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "login_sync",
                            "sync_type" to "achievements"
                        ))
                    }

                    analyticsManager.logEvent(AnalyticsEvents.LOGIN, mapOf("method" to "email"))
                    result.data?.let { analyticsManager.setUserId(it.uid) }

                    _uiState.update { it.copy(isLoading = false, loginSuccess = true) }
                    _events.send(AuthEvent.LoginSuccess)

                    if (syncErrors > 0) {
                        _events.send(AuthEvent.ShowWarning("auth_sync_warning"))
                    }

                    _events.send(AuthEvent.NavigateToMain)
                }

                is Result.Failure -> {
                    analyticsManager.logError(result.exception, mapOf(
                        "flow" to "login",
                        "method" to "email"
                    ))

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.exception as? AuthError
                        )
                    }
                    _events.send(AuthEvent.ShowError(result.exception.message ?: "Login failed"))
                }
            }
        }
    }

    fun onRegister() {
        val state = _uiState.value

        if (!state.isRegisterFormValid) {
            _uiState.update {
                it.copy(
                    nameError = validateName(state.name),
                    emailError = validateEmail(state.email),
                    passwordError = validatePassword(state.password),
                    confirmPasswordError = validateConfirmPassword(state.password, state.confirmPassword)
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = registerWithEmail(state.email, state.password, state.confirmPassword)) {
                is Result.Success -> {
                    var syncErrors = 0

                    try {
                        syncProfileWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "register_sync",
                            "sync_type" to "profile"
                        ))
                    }

                    try {
                        syncMediaListWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "register_sync",
                            "sync_type" to "media_list"
                        ))
                    }

                    try {
                        syncFavoriteEpisodesWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "register_sync",
                            "sync_type" to "favorite_episodes"
                        ))
                    }

                    try {
                        syncAchievementsWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "register_sync",
                            "sync_type" to "achievements"
                        ))
                    }

                    analyticsManager.logEvent(AnalyticsEvents.SIGN_UP, mapOf("method" to "email"))
                    result.data?.let { analyticsManager.setUserId(it.uid) }

                    _uiState.update { it.copy(isLoading = false, registerSuccess = true) }
                    _events.send(AuthEvent.RegisterSuccess)

                    if (syncErrors > 0) {
                        _events.send(AuthEvent.ShowWarning("auth_sync_warning"))
                    }

                    _events.send(AuthEvent.NavigateToMain)
                }

                is Result.Failure -> {
                    analyticsManager.logError(result.exception, mapOf(
                        "flow" to "register",
                        "method" to "email"
                    ))

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.exception as? AuthError
                        )
                    }
                    _events.send(AuthEvent.ShowError(result.exception.message ?: "Registration failed"))
                }
            }
        }
    }

    fun onGoogleSignIn(activityContext: Any? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleSignInLoading = true, error = null) }

            when (val result = loginWithGoogle(activityContext)) {
                is Result.Success -> {
                    analyticsManager.logEvent(AnalyticsEvents.LOGIN, mapOf("method" to "google"))
                    result.data?.let { analyticsManager.setUserId(it.uid) }

                    var syncErrors = 0

                    try {
                        syncProfileWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "google_signin_sync",
                            "sync_type" to "profile"
                        ))
                    }

                    try {
                        syncMediaListWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "google_signin_sync",
                            "sync_type" to "media_list"
                        ))
                    }

                    try {
                        syncFavoriteEpisodesWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "google_signin_sync",
                            "sync_type" to "favorite_episodes"
                        ))
                    }

                    try {
                        syncAchievementsWithFirestore()
                    } catch (e: Exception) {
                        syncErrors++
                        analyticsManager.logError(e, mapOf(
                            "flow" to "google_signin_sync",
                            "sync_type" to "achievements"
                        ))
                    }

                    _uiState.update { it.copy(isGoogleSignInLoading = false) }
                    _events.send(AuthEvent.GoogleSignInSuccess)

                    if (syncErrors > 0) {
                        _events.send(AuthEvent.ShowWarning("auth_sync_warning"))
                    }

                    _events.send(AuthEvent.NavigateToMain)
                }

                is Result.Failure -> {
                    if (result.exception !is AuthError.GoogleSignInCancelled) {
                        analyticsManager.logError(result.exception, mapOf(
                            "flow" to "login",
                            "method" to "google"
                        ))
                    }

                    _uiState.update {
                        it.copy(
                            isGoogleSignInLoading = false,
                            error = result.exception as? AuthError
                        )
                    }
                    _events.send(AuthEvent.ShowError(result.exception.message ?: "Google Sign-In failed"))
                }
            }
        }
    }

    fun onForgotPassword(email: String = _uiState.value.email) {
        val emailError = validateEmail(email)
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = sendPasswordReset(email)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordResetEmailSent = true
                        )
                    }
                    _events.send(AuthEvent.ShowSuccess("auth_password_reset_sent"))
                }

                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.exception as? AuthError
                        )
                    }
                    _events.send(AuthEvent.ShowError(result.exception.message ?: "Failed to send reset email"))
                }
            }
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            logout()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearForm() {
        _uiState.update {
            AuthState()
        }
    }

    private fun validateName(name: String): String? {
        return when {
            name.isBlank() -> null
            name.length < 2 -> "Name must be at least 2 characters"
            else -> null
        }
    }

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> null
            !email.contains("@") -> "Invalid email format"
            else -> null
        }
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> null
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    private fun validateConfirmPassword(password: String, confirmPassword: String): String? {
        return when {
            confirmPassword.isBlank() -> null
            password != confirmPassword -> "Passwords do not match"
            else -> null
        }
    }
}
