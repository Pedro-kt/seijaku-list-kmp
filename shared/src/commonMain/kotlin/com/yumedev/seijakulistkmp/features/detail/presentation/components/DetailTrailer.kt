package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.detail.presentation.model.TrailerUiModel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.PlayerPlay
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_play_trailer
import seijakulistkmp.shared.generated.resources.detail_trailer

@Composable
fun DetailTrailer(
    trailer: TrailerUiModel,
    onTrailerClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val scheme = MaterialTheme.colorScheme
    val siteName = trailer.site.replaceFirstChar { it.uppercase() }
    val description = stringResource(Res.string.detail_play_trailer, siteName)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_trailer))

        Surface(
            onClick = {
                haptics.tick()
                onTrailerClick(trailer.id, trailer.site)
            },
            shape = SmoothCornerShape(responsive.cornerRadius),
            color = scheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .semantics { contentDescription = description }
        ) {
            Box {
                if (trailer.thumbnail != null) {
                    AsyncImage(
                        model = trailer.thumbnail,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, scheme.scrim.copy(alpha = 0.35f))))
                )
                Surface(
                    shape = CircleShape,
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(responsive.largeIconSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = TablerIcons.Filled.PlayerPlay,
                            contentDescription = null,
                            modifier = Modifier.size(responsive.mediumIconSize)
                        )
                    }
                }
                Surface(
                    shape = SeijakuTheme.shapes.badge,
                    color = scheme.inverseSurface.copy(alpha = 0.85f),
                    contentColor = scheme.inverseOnSurface,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(responsive.mediumPadding)
                ) {
                    Text(
                        text = siteName,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .padding(horizontal = responsive.mediumSpacing, vertical = responsive.smallPadding)
                            .clearAndSetSemantics {}
                    )
                }
            }
        }
    }
}
