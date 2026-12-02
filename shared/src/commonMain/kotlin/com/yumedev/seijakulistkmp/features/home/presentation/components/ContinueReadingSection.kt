package com.yumedev.seijakulistkmp.features.home.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.continue_reading

@Composable
fun ContinueReadingSection(
    list: List<MediaListEntry>,
    onUpdateProgress: (Int, Int) -> Unit,
    onMediaClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    MediaProgressSection(
        title = stringResource(Res.string.continue_reading),
        list = list,
        mediaType = MediaType.MANGA,
        onUpdateProgress = onUpdateProgress,
        onMediaClick = onMediaClick,
        modifier = modifier
    )
}
