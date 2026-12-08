package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserLevel
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.animatedCount
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.animatedProgress
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.entrance
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_completion_percent
import seijakulistkmp.shared.generated.resources.achievements_count
import seijakulistkmp.shared.generated.resources.achievements_label
import seijakulistkmp.shared.generated.resources.achievements_level
import seijakulistkmp.shared.generated.resources.achievements_level_progress_description
import seijakulistkmp.shared.generated.resources.achievements_max_level
import seijakulistkmp.shared.generated.resources.achievements_points_to_level
import seijakulistkmp.shared.generated.resources.achievements_total_points
import seijakulistkmp.shared.generated.resources.achievements_welcome_hint

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LevelIndicator(
    userLevel: UserLevel,
    unlockedCount: Int,
    totalCount: Int,
    completionPercent: Int,
    showWelcome: Boolean,
    playIntro: Boolean,
    modifier: Modifier = Modifier
) {
    val nextLevel = userLevel.currentLevel + 1
    val progressDescription = if (userLevel.isMaxLevel) {
        stringResource(Res.string.achievements_max_level)
    } else {
        stringResource(Res.string.achievements_level_progress_description, nextLevel, userLevel.pointsToNextLevel)
    }
    val levelProgress = animatedProgress(
        target = if (userLevel.isMaxLevel) 1f else userLevel.progressToNextLevel,
        animateFromZero = playIntro,
        delayMillis = 200
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .entrance(play = playIntro, offset = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Box(
                        modifier = Modifier
                            .sizeIn(minWidth = 64.dp, minHeight = 64.dp)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userLevel.currentLevel.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clearAndSetSemantics { }
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.achievements_level, userLevel.currentLevel),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    TotalPointsText(totalPoints = userLevel.totalPoints, animate = playIntro)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { levelProgress.value },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .semantics { contentDescription = progressDescription },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = if (userLevel.isMaxLevel) {
                        stringResource(Res.string.achievements_max_level)
                    } else {
                        stringResource(Res.string.achievements_points_to_level, userLevel.pointsToNextLevel, nextLevel)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (userLevel.isMaxLevel) FontWeight.Bold else FontWeight.Normal,
                    color = if (userLevel.isMaxLevel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { },
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    UnlockedCountText(unlockedCount = unlockedCount, totalCount = totalCount, animate = playIntro)
                    Text(
                        text = stringResource(Res.string.achievements_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                Text(
                    text = stringResource(Res.string.achievements_completion_percent, "$completionPercent%"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (showWelcome) {
                Text(
                    text = stringResource(Res.string.achievements_welcome_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TotalPointsText(totalPoints: Int, animate: Boolean) {
    val points = animatedCount(target = totalPoints, animateFromZero = animate)
    Text(
        text = stringResource(Res.string.achievements_total_points, points.value),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun UnlockedCountText(unlockedCount: Int, totalCount: Int, animate: Boolean) {
    val unlocked = animatedCount(target = unlockedCount, animateFromZero = animate)
    Text(
        text = stringResource(Res.string.achievements_count, unlocked.value, totalCount),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}
