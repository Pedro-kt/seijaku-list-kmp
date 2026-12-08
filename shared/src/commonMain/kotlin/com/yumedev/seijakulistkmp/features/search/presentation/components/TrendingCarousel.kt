package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.error.ErrorUiMapper
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.core.utils.contrastingContentColor
import com.yumedev.seijakulistkmp.core.utils.rememberImageColors
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingMedia
import com.yumedev.seijakulistkmp.features.search.presentation.model.TrendingUiState
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.retry
import seijakulistkmp.shared.generated.resources.search_loading_results
import seijakulistkmp.shared.generated.resources.search_open_detail
import seijakulistkmp.shared.generated.resources.search_score
import seijakulistkmp.shared.generated.resources.search_trending_error

private val CarouselHeight = 220.dp
private val PreferredItemWidth = 150.dp

@Composable
fun TrendingSection(
    state: TrendingUiState,
    onItemClick: (TrendingMedia) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)) {
        when (state) {
            TrendingUiState.Loading -> TrendingPlaceholder()
            is TrendingUiState.Error -> TrendingError(
                message = stringResource(Res.string.search_trending_error) + ". " +
                    stringResource(ErrorUiMapper.mapToStringResource(state.errorType)),
                onRetry = onRetry
            )
            is TrendingUiState.Content -> {
                if (state.fromCache) CachedResultsNotice()
                TrendingCarousel(items = state.items, onItemClick = onItemClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrendingCarousel(
    items: List<TrendingMedia>,
    onItemClick: (TrendingMedia) -> Unit
) {
    val responsive = ResponsiveTheme.values
    val openLabel = stringResource(Res.string.search_open_detail)
    val carouselState = rememberCarouselState { items.size }
    HorizontalMultiBrowseCarousel(
        state = carouselState,
        preferredItemWidth = PreferredItemWidth,
        itemSpacing = responsive.mediumSpacing,
        contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
        modifier = Modifier
            .fillMaxWidth()
            .height(CarouselHeight)
    ) { index ->
        val item = items[index]
        val description = listOfNotNull(
            item.title,
            item.averageScore?.let { stringResource(Res.string.search_score, formatScore(it / 10.0)) }
        ).joinToString(", ")
        TrendingCard(
            item = item,
            onClickLabel = openLabel,
            description = description,
            onClick = { onItemClick(item) },
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
        )
    }
}

@Composable
private fun TrendingCard(
    item: TrendingMedia,
    onClickLabel: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val fallback = MaterialTheme.colorScheme.surfaceContainerHighest
    val imageColors by rememberImageColors(imageUrl = item.coverUrl, fallbackColor = fallback)
    val reduceMotion = LocalReduceMotion.current
    val dominant by animateColorAsState(
        targetValue = imageColors.dominant,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 400)
    )
    val contentColor = dominant.contrastingContentColor()

    Box(
        modifier = modifier
            .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics { contentDescription = description }
    ) {
        AsyncImage(
            model = item.coverUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to dominant.copy(alpha = 0.85f),
                        1f to dominant
                    )
                )
                .padding(
                    start = responsive.mediumPadding,
                    end = responsive.mediumPadding,
                    top = 40.dp,
                    bottom = responsive.mediumPadding
                )
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrendingPlaceholder() {
    val responsive = ResponsiveTheme.values
    val loadingLabel = stringResource(Res.string.search_loading_results)
    val carouselState = rememberCarouselState { 4 }
    HorizontalMultiBrowseCarousel(
        state = carouselState,
        preferredItemWidth = PreferredItemWidth,
        itemSpacing = responsive.mediumSpacing,
        userScrollEnabled = false,
        contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
        modifier = Modifier
            .fillMaxWidth()
            .height(CarouselHeight)
            .clearAndSetSemantics {
                contentDescription = loadingLabel
                liveRegion = LiveRegionMode.Polite
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        )
    }
}

@Composable
private fun TrendingError(message: String, onRetry: () -> Unit) {
    val responsive = ResponsiveTheme.values
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.extraLarge)
            .padding(responsive.largePadding)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(Res.string.retry))
        }
    }
}
