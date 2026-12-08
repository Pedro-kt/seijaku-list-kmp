package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.continue_watching

@Composable
fun ContinueWatchingSection(
    list: List<MediaListEntry>,
    onUpdateProgress: (Int, Int) -> Unit,
    onMediaClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    nextAiringByMediaId: Map<Int, NextAiring> = emptyMap(),
    currentTime: () -> Long = { 0L }
) {
    MediaProgressSection(
        title = stringResource(Res.string.continue_watching),
        list = list,
        mediaType = MediaType.ANIME,
        onUpdateProgress = onUpdateProgress,
        onMediaClick = onMediaClick,
        modifier = modifier,
        nextAiringByMediaId = nextAiringByMediaId,
        currentTime = currentTime
    )
}
