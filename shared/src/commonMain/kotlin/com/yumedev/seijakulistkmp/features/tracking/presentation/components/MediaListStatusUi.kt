package com.yumedev.seijakulistkmp.features.tracking.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Clock
import dev.seyfarth.tablericons.outlined.PlayerPause
import dev.seyfarth.tablericons.outlined.PlayerPlay
import dev.seyfarth.tablericons.outlined.Repeat
import dev.seyfarth.tablericons.outlined.X
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*

private val StatusCurrentColor = Color(0xFF2196F3)
private val StatusCompletedColor = Color(0xFF4CAF50)
private val StatusPlanningColor = Color(0xFF9E9E9E)
private val StatusPausedColor = Color(0xFFFFA726)
private val StatusDroppedColor = Color(0xFFEF5350)

@Composable
fun MediaListStatus.statusLabel(mediaType: MediaType): String {
    val isAnime = mediaType == MediaType.ANIME
    return when (this) {
        MediaListStatus.CURRENT -> if (isAnime) {
            stringResource(Res.string.list_status_watching)
        } else {
            stringResource(Res.string.list_status_reading)
        }
        MediaListStatus.COMPLETED -> stringResource(Res.string.list_status_completed)
        MediaListStatus.PLANNING -> if (isAnime) {
            stringResource(Res.string.list_status_plan_to_watch)
        } else {
            stringResource(Res.string.list_status_plan_to_read)
        }
        MediaListStatus.PAUSED -> stringResource(Res.string.list_status_paused)
        MediaListStatus.DROPPED -> stringResource(Res.string.list_status_dropped)
        MediaListStatus.REPEATING -> if (isAnime) {
            stringResource(Res.string.list_status_repeating)
        } else {
            stringResource(Res.string.list_status_rereading)
        }
    }
}

fun MediaListStatus.statusIcon(): ImageVector = when (this) {
    MediaListStatus.CURRENT -> TablerIcons.Outlined.PlayerPlay
    MediaListStatus.COMPLETED -> TablerIcons.Outlined.Check
    MediaListStatus.PLANNING -> TablerIcons.Outlined.Clock
    MediaListStatus.PAUSED -> TablerIcons.Outlined.PlayerPause
    MediaListStatus.DROPPED -> TablerIcons.Outlined.X
    MediaListStatus.REPEATING -> TablerIcons.Outlined.Repeat
}

@Composable
fun MediaListStatus.statusColor(): Color = when (this) {
    MediaListStatus.CURRENT -> StatusCurrentColor
    MediaListStatus.COMPLETED -> StatusCompletedColor
    MediaListStatus.PLANNING -> StatusPlanningColor
    MediaListStatus.PAUSED -> StatusPausedColor
    MediaListStatus.DROPPED -> StatusDroppedColor
    MediaListStatus.REPEATING -> MaterialTheme.colorScheme.tertiary
}
