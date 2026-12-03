package com.yumedev.seijakulistkmp.features.tracking.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.progress_input_max

private const val MAX_DIGITS = 4
private const val UNKNOWN_TOTAL = "?"
private val MinFieldWidth = 48.dp
private val MinTouchHeight = 48.dp
private val UnderlineGap = 4.dp
private val UnderlineThickness = 1.dp
private val UnderlineFocusedThickness = 2.dp

fun parseProgressInput(text: String, max: Int): Int? {
    val value = text.toIntOrNull() ?: return null
    return value.takeIf { it in 0..max }
}

@Composable
fun ProgressNumberField(
    value: Int,
    max: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    total: Int?,
    unit: String? = null,
    accessibilityLabel: String? = null,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    onValidityChange: (Boolean) -> Unit = {},
    onDone: () -> Unit = {}
) {
    var fieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(value.toString()))
    }
    val text = fieldValue.text

    LaunchedEffect(value, max) {
        if (parseProgressInput(fieldValue.text, max) != value) {
            val newText = value.toString()
            fieldValue = TextFieldValue(newText, selection = TextRange(newText.length))
        }
    }
    val isValid = parseProgressInput(text, max) != null
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    LaunchedEffect(isFocused) {
        if (isFocused) {
            fieldValue = fieldValue.copy(selection = TextRange(0, fieldValue.text.length))
        }
    }

    LaunchedEffect(isValid) {
        onValidityChange(isValid)
    }

    val numberColor = when {
        !isValid -> MaterialTheme.colorScheme.error
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    val underlineColor = when {
        !isValid -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val numberStyle = MaterialTheme.typography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = numberColor
    )
    val totalText = total?.toString() ?: UNKNOWN_TOTAL
    val suffix = buildString {
        append(" / ").append(totalText)
        if (unit != null) append(" ").append(unit)
    }
    val description = listOfNotNull(accessibilityLabel, "$text / $totalText").joinToString(", ")

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = fieldValue,
                onValueChange = { input ->
                    val digits = input.text.filter { it.isDigit() }.take(MAX_DIGITS)
                    fieldValue = if (digits == input.text) {
                        input
                    } else {
                        TextFieldValue(digits, selection = TextRange(digits.length))
                    }
                    parseProgressInput(digits, max)?.let { newValue ->
                        if (newValue != value) onValueChange(newValue)
                    }
                },
                enabled = enabled,
                singleLine = true,
                textStyle = numberStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                interactionSource = interactionSource,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { if (isValid) onDone() }),
                modifier = Modifier
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .widthIn(min = MinFieldWidth)
                    .width(IntrinsicSize.Min)
                    .heightIn(min = MinTouchHeight)
                    .semantics { contentDescription = description },
                decorationBox = { innerTextField ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        innerTextField()
                        Spacer(modifier = Modifier.height(UnderlineGap))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isFocused || !isValid) UnderlineFocusedThickness else UnderlineThickness)
                                .background(underlineColor, RoundedCornerShape(50))
                        )
                    }
                }
            )
            Text(
                text = suffix,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = UnderlineGap + UnderlineFocusedThickness)
            )
        }
        if (!isValid) {
            Text(
                text = stringResource(Res.string.progress_input_max, max),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
    }
}
