package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.ui.components.ShimmerPlaceholder

private const val SKELETON_CARDS = 4

@Composable
fun AchievementsLoadingSkeleton(
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 16.dp)
            .clearAndSetSemantics { },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Placeholder(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp),
            shape = RoundedCornerShape(24.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) {
                Placeholder(
                    modifier = Modifier
                        .width(96.dp)
                        .height(32.dp),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
        repeat(SKELETON_CARDS) {
            Placeholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun Placeholder(modifier: Modifier, shape: Shape) {
    if (LocalReduceMotion.current) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh, shape))
    } else {
        ShimmerPlaceholder(modifier = modifier, shape = shape)
    }
}
