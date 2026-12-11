package com.yumedev.seijakulistkmp.features.search.presentation.components

import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import com.yumedev.seijakulistkmp.ui.components.ExpressiveFilterChip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaFormat
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaStatus
import com.yumedev.seijakulistkmp.features.search.presentation.model.toApiValue
import com.yumedev.seijakulistkmp.features.search.presentation.model.toLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.filter_apply
import seijakulistkmp.shared.generated.resources.filter_format
import seijakulistkmp.shared.generated.resources.filter_min_score
import seijakulistkmp.shared.generated.resources.filter_reset
import seijakulistkmp.shared.generated.resources.filter_score_any
import seijakulistkmp.shared.generated.resources.filter_status
import seijakulistkmp.shared.generated.resources.filters_title

enum class FilterFormatSet {
    ANIME,
    MANGA,
    ALL
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchFilterBottomSheet(
    initialFilters: SearchFilters,
    formatSet: FilterFormatSet,
    onApply: (SearchFilters) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val isAnime = formatSet != FilterFormatSet.MANGA
    val availableFormats = when (formatSet) {
        FilterFormatSet.ANIME -> MediaFormat.forAnime()
        FilterFormatSet.MANGA -> MediaFormat.forManga()
        FilterFormatSet.ALL -> (MediaFormat.forAnime() + MediaFormat.forManga()).distinct()
    }

    var status by rememberSaveable { mutableStateOf(initialFilters.status) }
    var format by rememberSaveable { mutableStateOf(initialFilters.format) }
    var minScore by rememberSaveable { mutableStateOf(initialFilters.minScore) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val chipBorderColor = MaterialTheme.colorScheme.outline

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = responsive.horizontalPadding)
                .padding(bottom = responsive.xlargePadding),
            verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
        ) {
            Text(
                text = stringResource(Res.string.filters_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )

            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)) {
                Text(
                    text = stringResource(Res.string.filter_status),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    MediaStatus.all().forEach { option ->
                        val selected = status == option.toApiValue()
                        ExpressiveFilterChip(
                            selected = selected,
                            onClick = { status = option.toApiValue() },
                            label = { Text(option.toLabel(isAnime)) },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = chipBorderColor
                            ),
                            modifier = Modifier.semantics { role = Role.RadioButton }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)) {
                val scoreLabel = stringResource(Res.string.filter_min_score)
                val scoreValue = minScore?.let { formatScore(it) } ?: stringResource(Res.string.filter_score_any)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = scoreLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = scoreValue,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = (minScore ?: 0) / 10f,
                    onValueChange = { value ->
                        val scaled = (value * 10).toInt()
                        minScore = if (scaled == 0) null else scaled
                    },
                    valueRange = 0f..10f,
                    steps = 19,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = scoreLabel
                            stateDescription = scoreValue
                        }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)) {
                Text(
                    text = stringResource(Res.string.filter_format),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
                ) {
                    availableFormats.forEach { option ->
                        val selected = format == option.toApiValue()
                        ExpressiveFilterChip(
                            selected = selected,
                            onClick = { format = option.toApiValue() },
                            label = { Text(option.toLabel()) },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = chipBorderColor
                            ),
                            modifier = Modifier.semantics { role = Role.RadioButton }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                OutlinedButton(
                    onClick = {
                        status = null
                        format = null
                        minScore = null
                    },
                    modifier = Modifier.weight(1f),
                    shape = SmoothCornerShape(responsive.mediumPadding)
                ) {
                    Text(stringResource(Res.string.filter_reset))
                }
                Button(
                    onClick = {
                        onApply(SearchFilters(status = status, format = format, minScore = minScore))
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    shape = SmoothCornerShape(responsive.mediumPadding)
                ) {
                    Text(stringResource(Res.string.filter_apply))
                }
            }
        }
    }
}

private fun formatScore(score: Int): String {
    val whole = score / 10
    val decimal = score % 10
    return "$whole.$decimal"
}
