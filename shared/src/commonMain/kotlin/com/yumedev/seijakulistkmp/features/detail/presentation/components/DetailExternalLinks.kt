package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.detail.presentation.model.ExternalLinkUiModel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ExternalLink
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_more_links
import seijakulistkmp.shared.generated.resources.detail_read_on
import seijakulistkmp.shared.generated.resources.detail_watch_on

@Composable
fun DetailExternalLinks(
    links: List<ExternalLinkUiModel>,
    mediaType: MediaType,
    onLinkClick: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (links.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val (streaming, others) = links.partition { it.isStreaming }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(responsive.largePadding)
    ) {
        if (streaming.isNotEmpty()) {
            LinkGroup(
                title = stringResource(
                    if (mediaType == MediaType.ANIME) Res.string.detail_watch_on else Res.string.detail_read_on
                ),
                links = streaming,
                onLinkClick = onLinkClick
            )
        }
        if (others.isNotEmpty()) {
            LinkGroup(
                title = stringResource(Res.string.detail_more_links),
                links = others,
                onLinkClick = onLinkClick
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinkGroup(
    title: String,
    links: List<ExternalLinkUiModel>,
    onLinkClick: (String?) -> Unit
) {
    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    Column(verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)) {
        DetailSectionHeader(title = title)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
            verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
        ) {
            links.forEach { link ->
                ExternalLinkChip(
                    link = link,
                    onClick = {
                        haptics.tick()
                        onLinkClick(link.url)
                    }
                )
            }
        }
    }
}

@Composable
private fun ExternalLinkChip(
    link: ExternalLinkUiModel,
    onClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    Surface(
        onClick = onClick,
        shape = SeijakuTheme.shapes.chip,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.padding(
                start = responsive.smallPadding,
                end = responsive.largePadding,
                top = responsive.smallPadding,
                bottom = responsive.smallPadding
            ),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = link.backgroundColor,
                contentColor = link.textColor,
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (!link.iconUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = link.iconUrl,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Icon(
                            imageVector = TablerIcons.Outlined.ExternalLink,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Text(
                text = link.siteName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
