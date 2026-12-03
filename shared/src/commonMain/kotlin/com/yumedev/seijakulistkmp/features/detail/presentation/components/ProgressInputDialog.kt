package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ProgressNumberField
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.list_cancel
import seijakulistkmp.shared.generated.resources.list_save

@Composable
fun ProgressInputDialog(
    title: String,
    initialValue: Int,
    max: Int,
    total: Int?,
    unit: String?,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var value by rememberSaveable { mutableStateOf(initialValue.coerceIn(0, max)) }
    var isValid by remember { mutableStateOf(true) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ProgressNumberField(
                    value = value,
                    max = max,
                    onValueChange = { value = it },
                    total = total,
                    unit = unit,
                    accessibilityLabel = title,
                    onValidityChange = { isValid = it },
                    onDone = { onConfirm(value) },
                    focusRequester = focusRequester
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value) },
                enabled = isValid
            ) {
                Text(stringResource(Res.string.list_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.list_cancel))
            }
        }
    )
}
