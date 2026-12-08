package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementDescription
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementName
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.formatUnlockDate
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.tierLabel
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_close
import seijakulistkmp.shared.generated.resources.achievements_locked
import seijakulistkmp.shared.generated.resources.achievements_points_label
import seijakulistkmp.shared.generated.resources.achievements_points_short
import seijakulistkmp.shared.generated.resources.achievements_tier_label
import seijakulistkmp.shared.generated.resources.achievements_unlocked

@Composable
fun AchievementDetailDialog(
    userAchievement: UserAchievement,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val achievement = userAchievement.achievement

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AchievementBadge(
                    achievementId = achievement.id,
                    isUnlocked = userAchievement.isUnlocked,
                    size = 96.dp
                )

                Text(
                    text = achievementName(userAchievement),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )

                Text(
                    text = achievementDescription(userAchievement),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailStat(
                        value = tierLabel(achievement.tier),
                        label = stringResource(Res.string.achievements_tier_label),
                        highlight = false
                    )
                    DetailStat(
                        value = stringResource(Res.string.achievements_points_short, achievement.points),
                        label = stringResource(Res.string.achievements_points_label),
                        highlight = true
                    )
                }

                val unlockedAt = userAchievement.unlockedAt
                if (userAchievement.isUnlocked && unlockedAt != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .semantics(mergeDescendants = true) {},
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(Res.string.achievements_unlocked),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = formatUnlockDate(unlockedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.achievements_locked),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (userAchievement.progress > 0f) {
                            AchievementProgressBar(
                                currentValue = userAchievement.currentValue.coerceAtMost(userAchievement.targetValue),
                                targetValue = userAchievement.targetValue,
                                progress = userAchievement.progress,
                                showValues = true
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(Res.string.achievements_close))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailStat(value: String, label: String, highlight: Boolean) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
