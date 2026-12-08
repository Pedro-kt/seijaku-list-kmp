package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementDescription
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementName
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.formatUnlockDate
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.tierLabel
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_locked
import seijakulistkmp.shared.generated.resources.achievements_locked_progress
import seijakulistkmp.shared.generated.resources.achievements_points_short
import seijakulistkmp.shared.generated.resources.achievements_unlocked
import seijakulistkmp.shared.generated.resources.achievements_unlocked_on

@Composable
fun AchievementCard(
    userAchievement: UserAchievement,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val achievement = userAchievement.achievement
    val currentValue = userAchievement.currentValue.coerceAtMost(userAchievement.targetValue)
    val unlockedDate = userAchievement.unlockedAt?.takeIf { userAchievement.isUnlocked }?.let { formatUnlockDate(it) }
    val stateText = when {
        userAchievement.isUnlocked -> stringResource(Res.string.achievements_unlocked)
        userAchievement.progress > 0f -> stringResource(
            Res.string.achievements_locked_progress,
            currentValue,
            userAchievement.targetValue
        )
        else -> stringResource(Res.string.achievements_locked)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { stateDescription = stateText },
        onClick = onClick ?: {},
        enabled = onClick != null,
        colors = CardDefaults.cardColors(
            containerColor = if (userAchievement.isUnlocked) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
            disabledContainerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AchievementBadge(
                achievementId = achievement.id,
                isUnlocked = userAchievement.isUnlocked,
                size = 56.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = achievementName(userAchievement),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(Res.string.achievements_points_short, achievement.points),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = achievementDescription(userAchievement),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = tierLabel(achievement.tier),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!userAchievement.isUnlocked && userAchievement.progress > 0f) {
                    Spacer(modifier = Modifier.height(4.dp))

                    AchievementProgressBar(
                        currentValue = currentValue,
                        targetValue = userAchievement.targetValue,
                        progress = userAchievement.progress,
                        showValues = true
                    )
                }

                if (unlockedDate != null) {
                    Text(
                        text = stringResource(Res.string.achievements_unlocked_on, unlockedDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
