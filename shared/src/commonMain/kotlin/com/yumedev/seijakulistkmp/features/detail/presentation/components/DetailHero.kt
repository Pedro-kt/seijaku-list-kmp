package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.utils.contrastingContentColor
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusColor
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusIcon
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.statusLabel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.filled.Star
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_my_score
import seijakulistkmp.shared.generated.resources.detail_view_banner
import seijakulistkmp.shared.generated.resources.detail_view_cover

internal const val POSTER_ASPECT_RATIO = 2f / 3f
internal const val BANNER_EXTRA_FRACTION = 0.75f
internal const val POSTER_OVERLAP_FRACTION = 0.45f

@Composable
fun DetailHero(
    coverImageUrl: String?,
    bannerImageUrl: String?,
    titleNative: String?,
    metadata: String,
    topBarHeight: Dp,
    mediaType: MediaType,
    listStatus: MediaListStatus?,
    listScore: Float?,
    onImageClick: (DetailImageKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val surface = MaterialTheme.colorScheme.surface
    val viewBannerLabel = stringResource(Res.string.detail_view_banner)
    val viewCoverLabel = stringResource(Res.string.detail_view_cover)
    val posterWidth = responsive.cardWidth
    val posterHeight = posterWidth / POSTER_ASPECT_RATIO
    val bannerHeight = topBarHeight + posterHeight * BANNER_EXTRA_FRACTION

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .then(
                    if (bannerImageUrl != null) {
                        Modifier
                            .clickable(onClickLabel = viewBannerLabel, role = Role.Button) {
                                haptics.tick()
                                onImageClick(DetailImageKind.BANNER)
                            }
                            .semantics { contentDescription = viewBannerLabel }
                    } else {
                        Modifier
                    }
                )
        ) {
            AsyncImage(
                model = bannerImageUrl ?: coverImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (bannerImageUrl == null) Modifier.blur(24.dp) else Modifier)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to surface.copy(alpha = 0.7f),
                            0.45f to surface.copy(alpha = 0.2f),
                            1f to surface
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = DetailContentMaxWidth)
                .fillMaxWidth()
                .padding(top = bannerHeight - posterHeight * POSTER_OVERLAP_FRACTION)
                .padding(horizontal = responsive.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(responsive.largePadding),
                verticalAlignment = Alignment.Bottom
            ) {
                Surface(
                    onClick = {
                        haptics.tick()
                        onImageClick(DetailImageKind.COVER)
                    },
                    enabled = coverImageUrl != null,
                    modifier = Modifier
                        .width(posterWidth)
                        .aspectRatio(POSTER_ASPECT_RATIO)
                        .semantics { contentDescription = viewCoverLabel },
                    shape = SmoothCornerShape(responsive.cornerRadius),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 6.dp
                ) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = responsive.smallPadding),
                    verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
                ) {
                    if (titleNative != null) {
                        Text(
                            text = titleNative,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (metadata.isNotEmpty()) {
                        Text(
                            text = metadata,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (listStatus != null) {
                ListEntryBadge(
                    status = listStatus,
                    mediaType = mediaType,
                    score = listScore?.takeIf { it > 0f }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ListEntryBadge(
    status: MediaListStatus,
    mediaType: MediaType,
    score: Float?
) {
    val scheme = MaterialTheme.colorScheme
    val statusColor = status.statusColor()
    val statusContainer = statusColor.copy(alpha = STATUS_CONTAINER_ALPHA).compositeOver(scheme.surfaceContainerHigh)
    val outer = ChipHeight / 2

    Row(
        modifier = Modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        BadgeSegment(
            icon = status.statusIcon(),
            text = status.statusLabel(mediaType),
            polygon = MaterialShapes.Cookie4Sided,
            containerColor = statusContainer,
            contentColor = scheme.onSurface,
            accentColor = statusColor,
            onAccentColor = statusColor.contrastingContentColor(),
            shape = connectedShape(first = true, last = score == null, horizontal = true, outer = outer)
        )
        if (score != null) {
            val scoreText = formatUserScore(score)
            val description = stringResource(Res.string.detail_my_score, scoreText)
            BadgeSegment(
                icon = TablerIcons.Filled.Star,
                text = scoreText,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                accentColor = scheme.secondary,
                onAccentColor = scheme.onSecondary,
                shape = connectedShape(first = false, last = true, horizontal = true, outer = outer),
                modifier = Modifier.clearAndSetSemantics { contentDescription = description }
            )
        }
    }
}

@Composable
private fun BadgeSegment(
    icon: ImageVector,
    text: String,
    polygon: RoundedPolygon,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .semantics(mergeDescendants = true) {},
        shape = shape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = ChipHeight)
                .padding(
                    start = responsive.smallPadding,
                    end = responsive.mediumPadding + responsive.smallPadding,
                    top = responsive.smallPadding,
                    bottom = responsive.smallPadding
                ),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailShapeIcon(
                icon = icon,
                polygon = polygon,
                color = accentColor,
                iconTint = onAccentColor,
                size = ChipIconContainer,
                iconSize = ChipIconSize
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private const val STATUS_CONTAINER_ALPHA = 0.22f

internal fun formatUserScore(score: Float): String {
    val tenths = kotlin.math.round(score * 10f).toInt()
    return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
}
