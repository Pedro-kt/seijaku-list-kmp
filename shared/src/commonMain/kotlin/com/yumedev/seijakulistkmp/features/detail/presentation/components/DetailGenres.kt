package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_genres

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailGenres(
    genres: List<String>,
    onGenreClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (genres.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_genres))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
            verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
        ) {
            genres.forEach { genre ->
                Surface(
                    onClick = {
                        haptics.tick()
                        onGenreClick(genre)
                    },
                    shape = SeijakuTheme.shapes.chip,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = genre,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(
                            horizontal = responsive.largePadding,
                            vertical = responsive.mediumPadding
                        )
                    )
                }
            }
        }
    }
}
