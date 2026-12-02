package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportFailure
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.import_error_anilist
import seijakulistkmp.shared.generated.resources.import_error_no_connection
import seijakulistkmp.shared.generated.resources.import_result_close
import seijakulistkmp.shared.generated.resources.retry

@Composable
fun ImportFailureDialog(
    failure: ImportFailure,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val message = when (failure) {
        is ImportFailure.NoConnection -> stringResource(Res.string.import_error_no_connection)
        else -> stringResource(Res.string.import_error_anilist)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onRetry) {
                Text(text = stringResource(Res.string.retry))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.import_result_close))
            }
        }
    )
}
