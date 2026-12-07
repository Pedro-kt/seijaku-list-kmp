package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountPasswordError
import com.yumedev.seijakulistkmp.features.settings.presentation.model.DeleteAccountUiState
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Eye
import dev.seyfarth.tablericons.outlined.EyeOff
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.auth_password
import seijakulistkmp.shared.generated.resources.delete_account_cancel
import seijakulistkmp.shared.generated.resources.delete_account_confirm
import seijakulistkmp.shared.generated.resources.delete_account_confirmation_message
import seijakulistkmp.shared.generated.resources.delete_account_confirmation_title
import seijakulistkmp.shared.generated.resources.delete_account_hide_password
import seijakulistkmp.shared.generated.resources.delete_account_in_progress
import seijakulistkmp.shared.generated.resources.delete_account_password_message
import seijakulistkmp.shared.generated.resources.delete_account_show_password
import seijakulistkmp.shared.generated.resources.delete_account_too_many_requests
import seijakulistkmp.shared.generated.resources.delete_account_wrong_password

@Composable
fun DeleteAccountDialogs(
    state: DeleteAccountUiState,
    onConfirm: () -> Unit,
    onPasswordSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        DeleteAccountUiState.Idle -> Unit
        DeleteAccountUiState.VerifyingIdentity -> Unit
        DeleteAccountUiState.Confirming -> DeleteAccountConfirmationDialog(
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        is DeleteAccountUiState.PasswordRequired -> DeleteAccountPasswordDialog(
            isVerifying = state.isVerifying,
            error = state.error,
            onSubmit = onPasswordSubmit,
            onDismiss = onDismiss
        )
        DeleteAccountUiState.InProgress -> DeleteAccountProgressDialog()
    }
}

@Composable
private fun DeleteAccountConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.delete_account_confirmation_title)) },
        text = { Text(text = stringResource(Res.string.delete_account_confirmation_message)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(text = stringResource(Res.string.delete_account_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.delete_account_cancel))
            }
        }
    )
}

@Composable
private fun DeleteAccountPasswordDialog(
    isVerifying: Boolean,
    error: DeleteAccountPasswordError?,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val canSubmit = password.isNotBlank() && !isVerifying
    val errorText = when (error) {
        DeleteAccountPasswordError.WRONG_PASSWORD -> stringResource(Res.string.delete_account_wrong_password)
        DeleteAccountPasswordError.TOO_MANY_REQUESTS -> stringResource(Res.string.delete_account_too_many_requests)
        null -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = !isVerifying,
            dismissOnClickOutside = !isVerifying
        ),
        title = { Text(text = stringResource(Res.string.delete_account_confirmation_title)) },
        text = {
            Column {
                Text(text = stringResource(Res.string.delete_account_password_message))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(text = stringResource(Res.string.auth_password)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    enabled = !isVerifying,
                    isError = errorText != null,
                    supportingText = errorText?.let { { Text(text = it) } },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) TablerIcons.Outlined.EyeOff else TablerIcons.Outlined.Eye,
                                contentDescription = stringResource(
                                    if (passwordVisible) Res.string.delete_account_hide_password else Res.string.delete_account_show_password
                                )
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { if (canSubmit) onSubmit(password) }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(password) },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onError
                    )
                } else {
                    Text(text = stringResource(Res.string.delete_account_confirm))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isVerifying) {
                Text(text = stringResource(Res.string.delete_account_cancel))
            }
        }
    )
}

@Composable
private fun DeleteAccountProgressDialog() {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text(text = stringResource(Res.string.delete_account_in_progress)) },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        },
        confirmButton = {}
    )
}
