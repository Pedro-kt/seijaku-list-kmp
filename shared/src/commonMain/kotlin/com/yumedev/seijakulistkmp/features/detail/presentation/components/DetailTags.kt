package com.yumedev.seijakulistkmp.features.detail.presentation.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import com.yumedev.seijakulistkmp.core.haptics.LocalAppHaptics
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.detail.presentation.model.TagUiModel
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.detail_hide_spoiler_tags
import seijakulistkmp.shared.generated.resources.detail_show_all_tags
import seijakulistkmp.shared.generated.resources.detail_show_fewer_tags
import seijakulistkmp.shared.generated.resources.detail_show_spoiler_tags
import seijakulistkmp.shared.generated.resources.detail_tag_relevance
import seijakulistkmp.shared.generated.resources.detail_tags

private const val COLLAPSED_TAGS = 10

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailTags(
    tags: List<TagUiModel>,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tags.isEmpty()) return

    val responsive = ResponsiveTheme.values
    val haptics = LocalAppHaptics.current
    val reduceMotion = LocalReduceMotion.current
    var showSpoilers by rememberSaveable { mutableStateOf(false) }
    var showAll by rememberSaveable { mutableStateOf(false) }

    val spoilerCount = tags.count { it.isSpoiler }
    val visible = tags.filter { showSpoilers || !it.isSpoiler }
    val shown = if (showAll) visible else visible.take(COLLAPSED_TAGS)
    val sizeSpec = if (reduceMotion) snap<IntSize>() else MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding)
            .animateContentSize(animationSpec = sizeSpec),
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        DetailSectionHeader(title = stringResource(Res.string.detail_tags))

        if (shown.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
                verticalArrangement = Arrangement.spacedBy(responsive.mediumSpacing)
            ) {
                shown.forEach { tag ->
                    TagChip(
                        tag = tag,
                        onClick = {
                            haptics.tick()
                            onTagClick(tag.name)
                        }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(responsive.smallPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (visible.size > COLLAPSED_TAGS) {
                TextButton(
                    onClick = {
                        haptics.tick()
                        showAll = !showAll
                    }
                ) {
                    Text(stringResource(if (showAll) Res.string.detail_show_fewer_tags else Res.string.detail_show_all_tags))
                }
            }
            if (spoilerCount > 0) {
                TextButton(
                    onClick = {
                        haptics.toggle(!showSpoilers)
                        showSpoilers = !showSpoilers
                    }
                ) {
                    Text(
                        if (showSpoilers) {
                            stringResource(Res.string.detail_hide_spoiler_tags)
                        } else {
                            stringResource(Res.string.detail_show_spoiler_tags, spoilerCount)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TagChip(
    tag: TagUiModel,
    onClick: () -> Unit
) {
    val responsive = ResponsiveTheme.values
    val scheme = MaterialTheme.colorScheme
    val container = if (tag.isSpoiler) scheme.tertiaryContainer else scheme.surfaceContainerHigh
    val content = if (tag.isSpoiler) scheme.onTertiaryContainer else scheme.onSurface
    val description = tag.relevance?.let { stringResource(Res.string.detail_tag_relevance, tag.name, it) } ?: tag.name

    Surface(
        onClick = onClick,
        shape = SeijakuTheme.shapes.chip,
        color = container,
        contentColor = content,
        modifier = Modifier.semantics { contentDescription = description }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = responsive.largePadding, vertical = responsive.mediumPadding)
                .clearAndSetSemantics {},
            horizontalArrangement = Arrangement.spacedBy(responsive.smallPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tag.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            tag.relevance?.let { relevance ->
                Text(
                    text = relevance,
                    style = MaterialTheme.typography.labelMedium,
                    color = content.copy(alpha = 0.7f)
                )
            }
        }
    }
}
