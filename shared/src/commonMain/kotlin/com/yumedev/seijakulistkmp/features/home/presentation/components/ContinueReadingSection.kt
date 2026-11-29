package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

@Composable
fun ContinueReadingSection(
    list: List<MediaListEntry>,
    onUpdateProgress: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (list.size <= 1) return

    val responsive = ResponsiveTheme.values

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Continuar leyendo",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = responsive.mediumSpacing),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
        ) {
            items(
                items = list,
                key = { it.mediaId }
            ) { entry ->
                MediaProgressCard(
                    entry = entry,
                    mediaType = MediaType.MANGA,
                    onUpdateProgress = { newProgress ->
                        onUpdateProgress(entry.mediaId, newProgress)
                    }
                )
            }
        }
    }
}
