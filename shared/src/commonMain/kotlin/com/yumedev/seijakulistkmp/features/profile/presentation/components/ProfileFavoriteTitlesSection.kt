package com.yumedev.seijakulistkmp.features.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteMedia
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SmoothCornerShape
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Star
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.profile_favorite_titles_anime
import seijakulistkmp.shared.generated.resources.profile_favorite_titles_anime_empty
import seijakulistkmp.shared.generated.resources.profile_favorite_titles_manga
import seijakulistkmp.shared.generated.resources.profile_favorite_titles_manga_empty

private val FavoriteTitleCardWidth = 105.dp
private val FavoriteTitleCardHeight = 150.dp
private val FavoriteTitleGradientHeight = 60.dp
private const val EMPTY_CONTENT_ALPHA = 0.6f

@Composable
fun ProfileFavoriteTitlesSection(
    favorites: List<FavoriteMedia>,
    isAnime: Boolean,
    onFavoriteClick: (FavoriteMedia) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        Text(
            text = stringResource(
                if (isAnime) Res.string.profile_favorite_titles_anime else Res.string.profile_favorite_titles_manga
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .padding(horizontal = responsive.horizontalPadding)
                .semantics { heading() }
        )

        if (favorites.isEmpty()) {
            FavoriteTitlesEmpty(isAnime = isAnime)
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
            ) {
                items(favorites, key = { "${it.type.name}_${it.id}" }) { favorite ->
                    FavoriteTitleCard(
                        favorite = favorite,
                        onClick = { onFavoriteClick(favorite) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteTitleCard(
    favorite: FavoriteMedia,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current

    Card(
        onClick = {
            haptics.tick()
            onClick()
        },
        modifier = modifier.size(width = FavoriteTitleCardWidth, height = FavoriteTitleCardHeight),
        shape = SmoothCornerShape(responsive.mediumPadding),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (favorite.coverImageUrl != null) {
                AsyncImage(
                    model = favorite.coverImageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = TablerIcons.Outlined.Star,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(32.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            favorite.title?.let { title ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(FavoriteTitleGradientHeight)
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )
                Text(
                    text = title,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(responsive.smallSpacing),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FavoriteTitlesEmpty(isAnime: Boolean) {
    val responsive = ResponsiveTheme.values

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding, vertical = responsive.mediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = TablerIcons.Outlined.Star,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = EMPTY_CONTENT_ALPHA)
        )
        Text(
            text = stringResource(
                if (isAnime) Res.string.profile_favorite_titles_anime_empty else Res.string.profile_favorite_titles_manga_empty
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = EMPTY_CONTENT_ALPHA),
            textAlign = TextAlign.Center
        )
    }
}
