package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

@Composable
fun ContinueReadingSection(
    list: List<MediaListEntry>,
    onUpdateProgress: (Int, Int) -> Unit,
    onMediaClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (list.size <= 1) return

    val responsive = ResponsiveTheme.values
    val pagerState = rememberPagerState(pageCount = { list.size })

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Continuar leyendo",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = responsive.horizontalPadding)
        )

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
            pageSpacing = responsive.mediumSpacing,
            pageSize = PageSize.Fixed(280.dp)
        ) { page ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MediaProgressCard(
                    entry = list[page],
                    mediaType = MediaType.MANGA,
                    onUpdateProgress = { newProgress ->
                        onUpdateProgress(list[page].mediaId, newProgress)
                    },
                    onClick = { onMediaClick(list[page].mediaId) }
                )
            }
        }
    }
}
