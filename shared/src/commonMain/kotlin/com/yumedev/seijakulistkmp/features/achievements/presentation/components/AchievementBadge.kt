package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.AchievementDrawableMapper
import org.jetbrains.compose.resources.painterResource

@Composable
fun AchievementBadge(
    achievementId: String,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(AchievementDrawableMapper.getDrawable(achievementId, isUnlocked)),
            contentDescription = null,
            modifier = Modifier.size(size)
        )
    }
}
