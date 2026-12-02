package com.yumedev.seijakulistkmp.features.tracking.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ErrorReason
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ImportResult
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.import_result_and_more
import seijakulistkmp.shared.generated.resources.import_result_close
import seijakulistkmp.shared.generated.resources.import_result_conflicts
import seijakulistkmp.shared.generated.resources.import_result_errors
import seijakulistkmp.shared.generated.resources.import_result_not_found
import seijakulistkmp.shared.generated.resources.import_result_ok
import seijakulistkmp.shared.generated.resources.import_result_resolve_conflicts
import seijakulistkmp.shared.generated.resources.import_result_successful
import seijakulistkmp.shared.generated.resources.import_result_summary
import seijakulistkmp.shared.generated.resources.import_result_title
import seijakulistkmp.shared.generated.resources.import_result_total_processed
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

@Composable
fun ImportResultDialog(
    importResult: ImportResult,
    onDismiss: () -> Unit,
    onResolveConflicts: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val notFoundErrors = importResult.errors.filter { it.reason == ErrorReason.NOT_FOUND_ON_ANILIST }
    val otherErrors = importResult.errors.filter { it.reason != ErrorReason.NOT_FOUND_ON_ANILIST }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(Res.string.import_result_title))
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                Card(
                    shape = RoundedCornerShape(responsive.mediumSpacing),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(responsive.largePadding)
                    ) {
                        Text(
                            text = stringResource(Res.string.import_result_summary),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(responsive.mediumSpacing))

                        ResultRow(label = stringResource(Res.string.import_result_total_processed), value = importResult.totalProcessed.toString())
                        ResultRow(label = stringResource(Res.string.import_result_successful), value = importResult.successCount.toString())
                        ResultRow(label = stringResource(Res.string.import_result_conflicts), value = importResult.conflictCount.toString())
                        ResultRow(label = stringResource(Res.string.import_result_errors), value = importResult.errorCount.toString())
                    }
                }

                if (notFoundErrors.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(responsive.mediumSpacing),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(responsive.largePadding)
                        ) {
                            Text(
                                text = stringResource(Res.string.import_result_not_found),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(responsive.mediumSpacing))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                notFoundErrors.forEach { error ->
                                    Text(
                                        text = "• ${error.title ?: error.mediaId?.toString().orEmpty()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (otherErrors.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(responsive.mediumSpacing),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(responsive.largePadding)
                        ) {
                            Text(
                                text = stringResource(Res.string.import_result_errors),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(responsive.mediumSpacing))
                            otherErrors.take(3).forEach { error ->
                                Text(
                                    text = "• ${error.message}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (otherErrors.size > 3) {
                                Text(
                                    text = stringResource(Res.string.import_result_and_more, otherErrors.size - 3),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (importResult.hasConflicts) {
                Button(onClick = onResolveConflicts) {
                    Text(stringResource(Res.string.import_result_resolve_conflicts))
                }
            } else {
                Button(onClick = onDismiss) {
                    Text(stringResource(Res.string.import_result_ok))
                }
            }
        },
        dismissButton = if (importResult.hasConflicts) {
            {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.import_result_close))
                }
            }
        } else null
    )
}

@Composable
private fun ResultRow(label: String, value: String) {
    val responsive = ResponsiveTheme.values
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.width(responsive.mediumSpacing))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
