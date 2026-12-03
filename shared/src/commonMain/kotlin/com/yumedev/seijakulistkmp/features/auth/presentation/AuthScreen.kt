package com.yumedev.seijakulistkmp.features.auth.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.features.auth.presentation.components.LoginTab
import com.yumedev.seijakulistkmp.features.auth.presentation.components.RegisterTab
import com.yumedev.seijakulistkmp.features.main.presentation.MainScreen
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.components.AppSnackbarHost

class AuthScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel: AuthViewModel = koinInject()
        val state by viewModel.uiState.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        val authSyncWarning = stringResource(Res.string.auth_sync_warning)
        val authPasswordResetSent = stringResource(Res.string.auth_password_reset_sent)

        LaunchedEffect(Unit) {
            viewModel.events.collectLatest { event ->
                when (event) {
                    is AuthEvent.NavigateToMain -> {
                        navigator.popUntilRoot()
                        navigator.replace(MainScreen())
                    }
                    is AuthEvent.ShowError -> {
                        snackbarHostState.showSnackbar(
                            message = event.message,
                            duration = SnackbarDuration.Short
                        )
                    }
                    is AuthEvent.ShowSuccess -> {
                        val message = when (event.message) {
                            "auth_password_reset_sent" -> authPasswordResetSent
                            else -> event.message
                        }
                        snackbarHostState.showSnackbar(
                            message = message,
                            duration = SnackbarDuration.Short
                        )
                    }
                    is AuthEvent.ShowWarning -> {
                        val message = when (event.message) {
                            "auth_sync_warning" -> authSyncWarning
                            else -> event.message
                        }
                        snackbarHostState.showSnackbar(
                            message = message,
                            duration = SnackbarDuration.Long
                        )
                    }
                    else -> { /* Handle other events if needed */ }
                }
            }
        }

        AuthScreenContent(
            state = state,
            snackbarHostState = snackbarHostState,
            onNameChange = viewModel::onNameChange,
            onEmailChange = viewModel::onEmailChange,
            onPasswordChange = viewModel::onPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
            onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
            onAcceptTermsChange = viewModel::onAcceptTermsChange,
            onLogin = viewModel::onLogin,
            onRegister = viewModel::onRegister,
            onGoogleSignIn = viewModel::onGoogleSignIn,
            onForgotPassword = viewModel::onForgotPassword,
            onContinueWithoutAccount = {
                navigator.popUntilRoot()
                navigator.replace(MainScreen())
            }
        )
    }
}

@Composable
fun AuthScreenContent(
    state: AuthState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onAcceptTermsChange: (Boolean) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onGoogleSignIn: (Any?) -> Unit,
    onForgotPassword: (String) -> Unit,
    onContinueWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsiveValues = ResponsiveTheme.values
    var selectedTabIndex by remember { mutableStateOf(0) }

    val tabs = listOf(
        stringResource(Res.string.auth_tab_login),
        stringResource(Res.string.auth_tab_register)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(responsiveValues.horizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(
                    onClick = onContinueWithoutAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(responsiveValues.buttonHeight),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(
                        text = stringResource(Res.string.auth_continue_without_account),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = responsiveValues.horizontalPadding,
                        end = responsiveValues.horizontalPadding,
                        bottom = responsiveValues.verticalPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(responsiveValues.smallPadding)
            ) {
                Text(
                    text = stringResource(Res.string.auth_title),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(Res.string.auth_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (selectedTabIndex == index)
                                    FontWeight.Bold
                                else
                                    FontWeight.Normal
                            )
                        }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> LoginTab(
                    state = state,
                    onEmailChange = onEmailChange,
                    onPasswordChange = onPasswordChange,
                    onTogglePasswordVisibility = onTogglePasswordVisibility,
                    onLogin = onLogin,
                    onGoogleSignIn = onGoogleSignIn,
                    onForgotPassword = onForgotPassword,
                    onNavigateToRegister = { selectedTabIndex = 1 },
                    modifier = Modifier.fillMaxSize()
                )
                1 -> RegisterTab(
                    state = state,
                    onNameChange = onNameChange,
                    onEmailChange = onEmailChange,
                    onPasswordChange = onPasswordChange,
                    onConfirmPasswordChange = onConfirmPasswordChange,
                    onTogglePasswordVisibility = onTogglePasswordVisibility,
                    onToggleConfirmPasswordVisibility = onToggleConfirmPasswordVisibility,
                    onAcceptTermsChange = onAcceptTermsChange,
                    onRegister = onRegister,
                    onGoogleSignIn = onGoogleSignIn,
                    onNavigateToLogin = { selectedTabIndex = 0 },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
