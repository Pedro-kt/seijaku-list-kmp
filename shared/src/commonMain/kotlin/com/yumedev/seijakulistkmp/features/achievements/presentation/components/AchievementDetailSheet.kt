package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementDescription
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.achievementName
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.categoryLabel
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.entrance
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.formatUnlockDate
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.isHidden
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.requirementRule
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.tierLabel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.CircleCheck
import dev.seyfarth.tablericons.outlined.InfoCircle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_close
import seijakulistkmp.shared.generated.resources.achievements_how_to_title
import seijakulistkmp.shared.generated.resources.achievements_points_count
import seijakulistkmp.shared.generated.resources.achievements_points_label
import seijakulistkmp.shared.generated.resources.achievements_points_short
import seijakulistkmp.shared.generated.resources.achievements_progress_title
import seijakulistkmp.shared.generated.resources.achievements_remaining
import seijakulistkmp.shared.generated.resources.achievements_tier_label
import seijakulistkmp.shared.generated.resources.achievements_unlocked

private val SheetMaxWidth = 640.dp
private val CompactHeight = 480.dp
private const val LARGE_FONT_SCALE = 1.3f
private const val BADGE_ENTRANCE_DELAY_MS = 120L
private const val SHEEN_DURATION_MS = 1100
private const val SHEEN_ALPHA = 0.45f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementDetailSheet(
    userAchievement: UserAchievement,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val name = achievementName(userAchievement)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = SheetMaxWidth
    ) {
        BoxWithConstraints {
            val badgeSize = if (maxHeight < CompactHeight) 96.dp else 112.dp
            DetailContent(
                userAchievement = userAchievement,
                name = name,
                badgeSize = badgeSize,
                onClose = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                }
            )
        }
    }
}

@Composable
private fun DetailContent(
    userAchievement: UserAchievement,
    name: String,
    badgeSize: Dp,
    onClose: () -> Unit
) {
    val achievement = userAchievement.achievement
    val isHidden = userAchievement.isHidden
    val largeFont = LocalDensity.current.fontScale > LARGE_FONT_SCALE
    val rule = if (isHidden) null else requirementRule(achievement.requirement)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .semantics { paneTitle = name },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnimatedBadge(
            achievementId = achievement.id,
            isUnlocked = userAchievement.isUnlocked,
            badgeSize = badgeSize
        )

        Column(
            modifier = Modifier.entrance(play = true, delayMillis = 180L, offset = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = categoryLabel(achievement.categoryId),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = achievementDescription(userAchievement),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            StatTiles(
                tier = tierLabel(achievement.tier),
                points = achievement.points,
                stacked = largeFont
            )

            StatusBlock(userAchievement = userAchievement)

            if (rule != null) {
                InfoBlock(
                    icon = TablerIcons.Outlined.InfoCircle,
                    title = stringResource(Res.string.achievements_how_to_title),
                    body = stringResource(rule)
                )
            }

            FilledTonalButton(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(Res.string.achievements_close))
            }
        }
    }
}

@Composable
private fun AnimatedBadge(
    achievementId: String,
    isUnlocked: Boolean,
    badgeSize: Dp
) {
    val reduceMotion = LocalReduceMotion.current
    val scale = remember { Animatable(if (reduceMotion) 1f else 0.6f) }
    val rotation = remember { Animatable(if (reduceMotion || !isUnlocked) 0f else -8f) }
    val sweep = remember { Animatable(0f) }
    val surface = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val sheenColor = if (surface.luminance() >= onSurface.luminance()) surface else onSurface

    LaunchedEffect(Unit) {
        if (reduceMotion) return@LaunchedEffect
        delay(BADGE_ENTRANCE_DELAY_MS)
        val spec = spring<Float>(
            dampingRatio = if (isUnlocked) Spring.DampingRatioMediumBouncy else Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        )
        launch { rotation.animateTo(0f, spec) }
        scale.animateTo(1f, spec)
        if (isUnlocked) {
            sweep.animateTo(1f, tween(SHEEN_DURATION_MS, easing = LinearEasing))
        }
    }

    Box(
        modifier = Modifier
            .padding(top = 8.dp)
            .size(badgeSize)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = rotation.value
                val sweeping = sweep.value > 0f && sweep.value < 1f
                compositingStrategy = if (sweeping) CompositingStrategy.Offscreen else CompositingStrategy.Auto
            }
            .drawWithContent {
                drawContent()
                val progress = sweep.value
                if (progress > 0f && progress < 1f) {
                    val x = progress * size.width * 2f - size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, sheenColor.copy(alpha = SHEEN_ALPHA), Color.Transparent),
                            start = Offset(x, 0f),
                            end = Offset(x + size.width, size.height)
                        ),
                        blendMode = BlendMode.SrcAtop
                    )
                }
            }
    ) {
        AchievementBadge(
            achievementId = achievementId,
            isUnlocked = isUnlocked,
            size = badgeSize
        )
    }
}

@Composable
private fun StatTiles(tier: String, points: Int, stacked: Boolean) {
    val pointsDescription = pluralStringResource(Res.plurals.achievements_points_count, points, points)
    if (stacked) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(value = tier, label = stringResource(Res.string.achievements_tier_label), highlight = false, modifier = Modifier.fillMaxWidth())
            StatTile(
                value = stringResource(Res.string.achievements_points_short, points),
                label = stringResource(Res.string.achievements_points_label),
                highlight = true,
                spokenValue = pointsDescription,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(value = tier, label = stringResource(Res.string.achievements_tier_label), highlight = false, modifier = Modifier.weight(1f))
            StatTile(
                value = stringResource(Res.string.achievements_points_short, points),
                label = stringResource(Res.string.achievements_points_label),
                highlight = true,
                spokenValue = pointsDescription,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    highlight: Boolean,
    modifier: Modifier = Modifier,
    spokenValue: String? = null
) {
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = if (spokenValue != null) {
                    Modifier.semantics { contentDescription = spokenValue }
                } else {
                    Modifier
                }
            )
        }
    }
}

@Composable
private fun StatusBlock(userAchievement: UserAchievement) {
    val unlockedAt = userAchievement.unlockedAt
    when {
        userAchievement.isUnlocked -> InfoBlock(
            icon = TablerIcons.Outlined.CircleCheck,
            title = stringResource(Res.string.achievements_unlocked),
            body = unlockedAt?.let { formatUnlockDate(it) },
            highlighted = true
        )

        userAchievement.isHidden -> Unit

        else -> {
            val current = userAchievement.currentValue.coerceAtMost(userAchievement.targetValue)
            val remaining = (userAchievement.targetValue - current).coerceAtLeast(0)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) { },
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.achievements_progress_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AchievementProgressBar(
                    currentValue = current,
                    targetValue = userAchievement.targetValue,
                    progress = userAchievement.progress,
                    animateFromZero = true,
                    delayMillis = 250,
                    barHeight = 8.dp
                )
                if (remaining > 0) {
                    Text(
                        text = pluralStringResource(Res.plurals.achievements_remaining, remaining, remaining),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(
    icon: ImageVector,
    title: String,
    body: String?,
    highlighted: Boolean = false
) {
    val container = if (highlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    val content = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val secondary = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { },
        shape = RoundedCornerShape(16.dp),
        color = container,
        contentColor = content
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (body != null) {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = secondary
                    )
                }
            }
        }
    }
}
