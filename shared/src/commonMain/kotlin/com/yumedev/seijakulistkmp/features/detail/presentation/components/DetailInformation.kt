package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.yumedev.seijakulistkmp.features.detail.presentation.model.InformationItemUiModel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_information

@Composable
fun DetailInformation(
    items: List<InformationItemUiModel>,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val responsive = ResponsiveTheme.values
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_information))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = SmoothCornerShape(responsive.cornerRadius),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(modifier = Modifier.padding(horizontal = responsive.largePadding, vertical = responsive.smallPadding)) {
                items.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                    InformationRow(item)
                }
            }
        }
    }
}

@Composable
private fun InformationRow(item: InformationItemUiModel) {
    val responsive = ResponsiveTheme.values
    val stacked = LocalDensity.current.fontScale >= STACKED_FONT_SCALE
    val rowModifier = Modifier
        .fillMaxWidth()
        .padding(vertical = responsive.mediumPadding + responsive.smallPadding)
        .semantics(mergeDescendants = true) {}

    if (stacked) {
        Column(
            modifier = rowModifier,
            verticalArrangement = Arrangement.spacedBy(responsive.smallPadding)
        ) {
            InformationLabel(item.label)
            InformationValue(item.value, TextAlign.Start)
        }
    } else {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.spacedBy(responsive.largePadding),
            verticalAlignment = Alignment.Top
        ) {
            InformationLabel(item.label, Modifier.weight(LABEL_WEIGHT))
            InformationValue(item.value, TextAlign.End, Modifier.weight(1f - LABEL_WEIGHT))
        }
    }
}

@Composable
private fun InformationLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
private fun InformationValue(text: String, textAlign: TextAlign, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = textAlign,
        modifier = modifier
    )
}

private const val LABEL_WEIGHT = 0.4f
private const val STACKED_FONT_SCALE = 1.3f
