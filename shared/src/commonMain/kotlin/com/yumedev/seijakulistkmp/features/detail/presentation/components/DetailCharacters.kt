package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.detail.presentation.model.CharacterUiModel
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme

@Composable
fun DetailCharacters(
    characters: List<CharacterUiModel>,
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentInset: Dp = ResponsiveTheme.values.horizontalPadding
) {
    if (characters.isEmpty()) return

    val responsive = ResponsiveTheme.values
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(
            title = stringResource(Res.string.detail_main_characters),
            modifier = Modifier.padding(horizontal = contentInset)
        )

        val listState = rememberLazyListState()
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumPadding),
            contentPadding = PaddingValues(horizontal = contentInset),
            flingBehavior = rememberCardSnapFling(listState)
        ) {
            items(characters, key = { it.id }) { character ->
                CharacterItem(
                    character = character,
                    onClick = { onCharacterClick(character.id) }
                )
            }
        }
    }
}

@Composable
private fun CharacterItem(
    character: CharacterUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource)

    Surface(
        onClick = {
            haptics.tick()
            onClick()
        },
        shape = SeijakuTheme.shapes.medium,
        color = Color.Transparent,
        interactionSource = interactionSource,
        modifier = modifier
            .width(responsive.cardWidth * CHARACTER_CARD_WIDTH_FRACTION)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = responsive.smallPadding, horizontal = responsive.smallPadding)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
        ) {
            Surface(
                modifier = Modifier.size(responsive.largeIconSize + responsive.largePadding),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                if (character.imageUrl != null) {
                    AsyncImage(
                        model = character.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = character.name.take(1),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = character.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = character.roleText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private const val CHARACTER_CARD_WIDTH_FRACTION = 0.8f
