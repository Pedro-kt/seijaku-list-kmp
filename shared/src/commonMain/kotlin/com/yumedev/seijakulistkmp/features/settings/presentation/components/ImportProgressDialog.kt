package com.yumedev.seijakulistkmp.features.settings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportProgress
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.import_progress_resolving
import seijakulistkmp.shared.generated.resources.import_progress_saving
import seijakulistkmp.shared.generated.resources.import_progress_title
import seijakulistkmp.shared.generated.resources.list_cancel

@Composable
fun ImportProgressDialog(
    progress: ImportProgress,
    onCancel: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val canCancel = progress is ImportProgress.Resolving

    AlertDialog(
        onDismissRequest = { if (canCancel) onCancel() },
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        ),
        title = { Text(text = stringResource(Res.string.import_progress_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                when (progress) {
                    is ImportProgress.Resolving -> {
                        if (progress.total > 0) {
                            Text(
                                text = stringResource(
                                    Res.string.import_progress_resolving,
                                    progress.done,
                                    progress.total
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(
                                progress = {
                                    (progress.done.toFloat() / progress.total.toFloat()).coerceIn(0f, 1f)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                    ImportProgress.Saving -> {
                        Text(
                            text = stringResource(Res.string.import_progress_saving),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCancel, enabled = canCancel) {
                Text(text = stringResource(Res.string.list_cancel))
            }
        }
    )
}
