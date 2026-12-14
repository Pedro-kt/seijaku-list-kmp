package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.detail.domain.model.SynopsisSegment
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_read_less
import seijakulistkmp.shared.generated.resources.detail_read_more
import seijakulistkmp.shared.generated.resources.detail_spoiler_hidden
import seijakulistkmp.shared.generated.resources.detail_synopsis

private const val COLLAPSED_LINES = 5

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetailSynopsis(
    segments: List<SynopsisSegment>,
    modifier: Modifier = Modifier
) {
    if (segments.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val reduceMotion = LocalReduceMotion.current
    val scheme = MaterialTheme.colorScheme

    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var revealedSpoilers by rememberSaveable { mutableStateOf("") }
    var overflows by remember(segments) { mutableStateOf(false) }

    val revealed = remember(revealedSpoilers) {
        revealedSpoilers.split(',').mapNotNull { it.toIntOrNull() }.toSet()
    }
    val hiddenLabel = stringResource(Res.string.detail_spoiler_hidden)
    val hiddenStyle = SpanStyle(
        background = scheme.tertiaryContainer,
        color = scheme.onTertiaryContainer,
        fontWeight = FontWeight.Medium
    )
    val revealedStyle = SpanStyle(background = scheme.tertiaryContainer.copy(alpha = 0.35f))

    val text = buildAnnotatedString {
        segments.forEachIndexed { index, segment ->
            when (segment) {
                is SynopsisSegment.Plain -> append(segment.text)
                is SynopsisSegment.Spoiler -> if (index in revealed) {
                    withStyle(revealedStyle) { append(segment.text) }
                } else {
                    val link = LinkAnnotation.Clickable(
                        tag = "spoiler_$index",
                        styles = TextLinkStyles(style = hiddenStyle)
                    ) {
                        haptics.tick()
                        revealedSpoilers = (revealed + index).joinToString(",")
                    }
                    withLink(link) { append(" $hiddenLabel ") }
                }
            }
        }
    }

    val sizeSpec = if (reduceMotion) snap<IntSize>() else MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_synopsis))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            maxLines = if (isExpanded) Int.MAX_VALUE else COLLAPSED_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { layout ->
                if (!isExpanded && layout.hasVisualOverflow) overflows = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = sizeSpec)
        )

        if (overflows || isExpanded) {
            TextButton(
                onClick = {
                    haptics.tick()
                    isExpanded = !isExpanded
                }
            ) {
                Text(
                    text = stringResource(if (isExpanded) Res.string.detail_read_less else Res.string.detail_read_more),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
