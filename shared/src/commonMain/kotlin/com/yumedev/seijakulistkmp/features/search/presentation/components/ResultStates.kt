package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.core.error.ErrorType
import com.yumedev.seijakulistkmp.core.error.ErrorUiMapper
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.AlertCircle
import dev.seyfarth.tablericons.outlined.CloudOff
import dev.seyfarth.tablericons.outlined.MoodEmpty
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.retry
import seijakulistkmp.shared.generated.resources.search_cached_notice
import seijakulistkmp.shared.generated.resources.search_load_more_error
import seijakulistkmp.shared.generated.resources.search_loading_results
import seijakulistkmp.shared.generated.resources.search_no_results
import seijakulistkmp.shared.generated.resources.search_no_results_for
import seijakulistkmp.shared.generated.resources.search_no_results_scope_hint

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchLoadingState(modifier: Modifier = Modifier) {
    val loadingLabel = stringResource(Res.string.search_loading_results)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp)
            .semantics {
                contentDescription = loadingLabel
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center
    ) {
        LoadingIndicator()
    }
}

@Composable
fun SearchEmptyState(
    query: String?,
    modifier: Modifier = Modifier
) {
    val title = if (query.isNullOrBlank()) {
        stringResource(Res.string.search_no_results)
    } else {
        stringResource(Res.string.search_no_results_for, query)
    }
    StateMessage(
        icon = { Icon(TablerIcons.Outlined.MoodEmpty, contentDescription = null, modifier = Modifier.size(40.dp)) },
        title = title,
        message = stringResource(Res.string.search_no_results_scope_hint),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
fun SearchErrorState(
    errorType: ErrorType,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    StateMessage(
        icon = {
            Icon(
                TablerIcons.Outlined.AlertCircle,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = stringResource(ErrorUiMapper.mapToStringResource(errorType)),
        message = null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
        action = {
            FilledTonalButton(onClick = onRetry) {
                Text(stringResource(Res.string.retry))
            }
        }
    )
}

@Composable
fun CachedResultsNotice(modifier: Modifier = Modifier) {
    val responsive = ResponsiveTheme.values
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(responsive.mediumPadding),
            horizontalArrangement = Arrangement.spacedBy(responsive.mediumSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(TablerIcons.Outlined.CloudOff, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = stringResource(Res.string.search_cached_notice),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadMoreFooter(
    isLoading: Boolean,
    error: ErrorType?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = responsive.largePadding),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoading -> LoadingIndicator(modifier = Modifier.size(40.dp))
            error != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
            ) {
                Text(
                    text = stringResource(Res.string.search_load_more_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onRetry) {
                    Text(stringResource(Res.string.retry))
                }
            }
        }
    }
}

@Composable
private fun StateMessage(
    icon: @Composable () -> Unit,
    title: String,
    message: String?,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    val responsive = ResponsiveTheme.values
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = responsive.horizontalPadding * 2, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(responsive.mediumPadding)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Box(modifier = Modifier.padding(responsive.largePadding)) { icon() }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (message != null) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        action?.invoke()
    }
}
