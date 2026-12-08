package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementDescription
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementName
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.formatUnlockDate
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.isHidden
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.pressScale
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.tierLabel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Check
import dev.seyfarth.tablericons.outlined.Lock
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_locked
import seijakulistkmp.shared.generated.resources.achievements_locked_progress
import seijakulistkmp.shared.generated.resources.achievements_open_detail
import seijakulistkmp.shared.generated.resources.achievements_points_count
import seijakulistkmp.shared.generated.resources.achievements_points_short
import seijakulistkmp.shared.generated.resources.achievements_unlocked
import seijakulistkmp.shared.generated.resources.achievements_unlocked_on

private const val LARGE_FONT_SCALE = 1.3f

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementCard(
    userAchievement: UserAchievement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val achievement = userAchievement.achievement
    val isUnlocked = userAchievement.isUnlocked
    val isHidden = userAchievement.isHidden
    val currentValue = userAchievement.currentValue.coerceAtMost(userAchievement.targetValue)
    val unlockedDate = userAchievement.unlockedAt?.takeIf { isUnlocked }?.let { formatUnlockDate(it) }
    val largeFont = LocalDensity.current.fontScale > LARGE_FONT_SCALE
    val badgeSize = if (largeFont) 48.dp else 56.dp
    val interactionSource = remember { MutableInteractionSource() }

    val pointsDescription = pluralStringResource(Res.plurals.achievements_points_count, achievement.points, achievement.points)
    val statusText = when {
        isUnlocked && unlockedDate != null -> stringResource(Res.string.achievements_unlocked_on, unlockedDate)
        isUnlocked -> stringResource(Res.string.achievements_unlocked)
        !isHidden && userAchievement.progress > 0f -> stringResource(
            Res.string.achievements_locked_progress,
            currentValue,
            userAchievement.targetValue
        )
        else -> stringResource(Res.string.achievements_locked)
    }
    val openLabel = stringResource(Res.string.achievements_open_detail)
    val openDetail = onClick

    Card(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .semantics {
                role = Role.Button
                stateDescription = statusText
                onClick(label = openLabel) {
                    openDetail()
                    true
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BadgeWithStatus(
                achievementId = achievement.id,
                isUnlocked = isUnlocked,
                size = badgeSize
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = achievementName(userAchievement),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = achievementDescription(userAchievement),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    TierChip(
                        label = tierLabel(achievement.tier),
                        highlighted = isUnlocked
                    )
                    Text(
                        text = stringResource(Res.string.achievements_points_short, achievement.points),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.semantics { contentDescription = pointsDescription }
                    )
                    if (unlockedDate != null) {
                        Text(
                            text = unlockedDate,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clearAndSetSemantics { }
                        )
                    }
                }

                if (!isUnlocked && !isHidden) {
                    AchievementProgressBar(
                        currentValue = currentValue,
                        targetValue = userAchievement.targetValue,
                        progress = userAchievement.progress,
                        modifier = Modifier.clearAndSetSemantics { }
                    )
                }
            }
        }
    }
}

@Composable
fun BadgeWithStatus(
    achievementId: String,
    isUnlocked: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val indicatorSize = (size.value * 0.36f).coerceIn(18f, 28f).dp
    Box(modifier = modifier.size(size)) {
        AchievementBadge(
            achievementId = achievementId,
            isUnlocked = isUnlocked,
            size = size
        )
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(indicatorSize),
            shape = CircleShape,
            color = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = if (isUnlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isUnlocked) TablerIcons.Outlined.Check else TablerIcons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(indicatorSize * 0.6f)
                )
            }
        }
    }
}

@Composable
fun TierChip(
    label: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (highlighted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (highlighted) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
