package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.yumedev.seijakulistkmp.features.settings.presentation.model.LogoutUiState
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.logout_cancel
import seijakulistkmp.shared.generated.resources.logout_confirm
import seijakulistkmp.shared.generated.resources.logout_confirmation_message
import seijakulistkmp.shared.generated.resources.logout_confirmation_title
import seijakulistkmp.shared.generated.resources.logout_force
import seijakulistkmp.shared.generated.resources.logout_in_progress
import seijakulistkmp.shared.generated.resources.logout_pending_message
import seijakulistkmp.shared.generated.resources.logout_pending_title
import seijakulistkmp.shared.generated.resources.logout_retry

@Composable
fun LogoutDialogs(
    logoutState: LogoutUiState,
    onConfirm: () -> Unit,
    onRetry: () -> Unit,
    onForce: () -> Unit,
    onDismiss: () -> Unit
) {
    when (logoutState) {
        LogoutUiState.Idle -> Unit
        LogoutUiState.Confirming -> LogoutConfirmationDialog(
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        LogoutUiState.InProgress -> LogoutProgressDialog()
        is LogoutUiState.PendingChanges -> LogoutPendingChangesDialog(
            onRetry = onRetry,
            onForce = onForce,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.logout_confirmation_title)) },
        text = { Text(text = stringResource(Res.string.logout_confirmation_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(Res.string.logout_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.logout_cancel))
            }
        }
    )
}

@Composable
private fun LogoutProgressDialog() {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text(text = stringResource(Res.string.logout_in_progress)) },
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

@Composable
private fun LogoutPendingChangesDialog(
    onRetry: () -> Unit,
    onForce: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.logout_pending_title)) },
        text = { Text(text = stringResource(Res.string.logout_pending_message)) },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(onClick = onRetry) {
                    Text(text = stringResource(Res.string.logout_retry))
                }
                TextButton(
                    onClick = onForce,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = stringResource(Res.string.logout_force))
                }
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(Res.string.logout_cancel))
                }
            }
        }
    )
}
