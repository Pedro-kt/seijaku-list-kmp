package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.ui.components.CollapsingTopBarDefaults
import com.yumedev.seijakulistkmp.ui.components.ShimmerPlaceholder
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSkeleton(onBack: () -> Unit) {
    val responsive = ResponsiveTheme.values
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        topBar = {
            DetailTopBar(
                onBackClick = onBack,
                onFavoriteClick = {},
                onShareClick = {},
                isFavorite = false,
                title = "",
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        val topBarHeight = paddingValues.calculateTopPadding()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState(), enabled = false)
                .clearAndSetSemantics {},
            verticalArrangement = Arrangement.spacedBy(responsive.xlargePadding)
        ) {
            HeroSkeleton(topBarHeight = topBarHeight)
            DetailContentWidth { StatsSkeleton() }
            DetailContentWidth { SynopsisSkeleton() }
        }
    }
}

@Composable
private fun HeroSkeleton(topBarHeight: Dp) {
    val responsive = ResponsiveTheme.values
    val scheme = MaterialTheme.colorScheme
    val lineShape = SmoothCornerShape(responsive.mediumPadding)
    val posterWidth = responsive.cardWidth
    val posterHeight = posterWidth / POSTER_ASPECT_RATIO
    val bannerHeight = topBarHeight + posterHeight * BANNER_EXTRA_FRACTION
    val titleHeight = responsive.largeIconSize / 2

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .background(
                    Brush.verticalGradient(
                        0f to scheme.surfaceContainerHigh,
                        1f to scheme.surface
                    )
                )
        )

        ShimmerPlaceholder(
            modifier = Modifier
                .padding(
                    top = topBarHeight - CollapsingTopBarDefaults.ExpandedTitleBottomPadding - titleHeight,
                    start = CollapsingTopBarDefaults.HorizontalPadding
                )
                .fillMaxWidth(TITLE_WIDTH_FRACTION)
                .height(titleHeight),
            shape = lineShape
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = DetailContentMaxWidth)
                .fillMaxWidth()
                .padding(top = bannerHeight - posterHeight * POSTER_OVERLAP_FRACTION)
                .padding(horizontal = responsive.horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(responsive.largePadding),
            verticalAlignment = Alignment.Bottom
        ) {
            ShimmerPlaceholder(
                modifier = Modifier
                    .width(posterWidth)
                    .aspectRatio(POSTER_ASPECT_RATIO),
                shape = SmoothCornerShape(responsive.cornerRadius)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = responsive.smallPadding),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                ShimmerPlaceholder(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(responsive.iconSize),
                    shape = lineShape
                )
                ShimmerPlaceholder(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(responsive.largePadding),
                    shape = lineShape
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatsSkeleton() {
    val responsive = ResponsiveTheme.values
    val outer = responsive.cornerRadius * 2

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        repeat(STAT_COUNT) { index ->
            ShimmerPlaceholder(
                modifier = Modifier
                    .weight(1f)
                    .height(StatTileHeight),
                shape = connectedShape(
                    first = index == 0,
                    last = index == STAT_COUNT - 1,
                    horizontal = true,
                    outer = outer
                )
            )
        }
    }
}

@Composable
private fun SynopsisSkeleton() {
    val responsive = ResponsiveTheme.values
    val lineShape = SmoothCornerShape(responsive.mediumPadding)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
    ) {
        ShimmerPlaceholder(
            modifier = Modifier
                .fillMaxWidth(0.35f)
                .height(responsive.mediumIconSize),
            shape = lineShape
        )
        repeat(SYNOPSIS_LINES) { index ->
            ShimmerPlaceholder(
                modifier = Modifier
                    .fillMaxWidth(if (index == SYNOPSIS_LINES - 1) 0.6f else 1f)
                    .height(responsive.largePadding),
                shape = lineShape
            )
        }
    }
}

private val StatTileHeight = 120.dp
private const val TITLE_WIDTH_FRACTION = 0.65f
private const val STAT_COUNT = 3
private const val SYNOPSIS_LINES = 4
