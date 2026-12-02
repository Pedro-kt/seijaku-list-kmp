package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaFormat
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaStatus
import com.yumedev.seijakulistkmp.features.search.presentation.model.SearchFilter
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchFilterBottomSheet(
    mediaType: SearchFilter,
    selectedStatus: MediaStatus,
    selectedFormat: MediaFormat,
    minScore: Int?,
    onStatusChange: (MediaStatus) -> Unit,
    onFormatChange: (MediaFormat) -> Unit,
    onMinScoreChange: (Int?) -> Unit,
    onReset: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val isAnime = mediaType == SearchFilter.ANIME
    val availableFormats = if (isAnime) {
        MediaFormat.forAnime()
    } else {
        MediaFormat.forManga()
    }
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = responsive.horizontalPadding)
                .padding(bottom = responsive.xlargePadding),
            verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
        ) {
            Text(
                text = stringResource(Res.string.filters_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                Text(
                    text = stringResource(Res.string.filter_status),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    MediaStatus.all().forEach { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { onStatusChange(status) },
                            label = { Text(status.toLabel(isAnime)) }
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(Res.string.filter_min_score),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (minScore != null) {
                            (minScore / 10.0).toString()
                        } else {
                            stringResource(Res.string.filter_score_any)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = (minScore ?: 0) / 10f,
                    onValueChange = { value ->
                        val scoreValue = (value * 10).toInt()
                        onMinScoreChange(if (scoreValue == 0) null else scoreValue)
                    },
                    valueRange = 0f..10f,
                    steps = 19,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                Text(
                    text = stringResource(Res.string.filter_format),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    availableFormats.forEach { format ->
                        FilterChip(
                            selected = selectedFormat == format,
                            onClick = { onFormatChange(format) },
                            label = { Text(format.toLabel()) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(responsive.mediumPadding)
                ) {
                    Text(stringResource(Res.string.filter_reset))
                }

                Button(
                    onClick = {
                        onApply()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(responsive.mediumPadding)
                ) {
                    Text(stringResource(Res.string.filter_apply))
                }
            }
        }
    }
}
