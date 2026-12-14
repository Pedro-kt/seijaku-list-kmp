package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.DetailFormatters
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Clock
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_next_episode_countdown
import seijakulistkmp.shared.generated.resources.detail_time_days
import seijakulistkmp.shared.generated.resources.detail_time_hours
import seijakulistkmp.shared.generated.resources.detail_time_minutes

@Composable
fun DetailNextAiring(
    episode: Int,
    airingAt: Long,
    nowSeconds: Long,
    modifier: Modifier = Modifier
) {
    val secondsLeft = DetailFormatters.secondsUntil(airingAt, nowSeconds)
    if (secondsLeft <= 0) return

    val responsive = ResponsiveTheme.values
    val countdown = DetailFormatters.formatCountdown(
        secondsLeft = secondsLeft,
        daysLabel = stringResource(Res.string.detail_time_days),
        hoursLabel = stringResource(Res.string.detail_time_hours),
        minutesLabel = stringResource(Res.string.detail_time_minutes)
    )

    Surface(
        modifier = modifier
            .padding(horizontal = responsive.horizontalPadding)
            .semantics(mergeDescendants = true) {},
        shape = SeijakuTheme.shapes.chip,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = responsive.mediumPadding, vertical = responsive.smallPadding),
            horizontalArrangement = Arrangement.spacedBy(responsive.smallPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(TablerIcons.Outlined.Clock, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = stringResource(Res.string.detail_next_episode_countdown, episode, countdown),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
