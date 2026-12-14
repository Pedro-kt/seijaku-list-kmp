package com.yumedev.seijakulistkmp.features.search.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.ui.theme.ResponsiveTheme
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Book
import dev.seyfarth.tablericons.outlined.Movie
import dev.seyfarth.tablericons.outlined.Search
import dev.seyfarth.tablericons.outlined.User
import dev.seyfarth.tablericons.outlined.X
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.search_recent_scope
import seijakulistkmp.shared.generated.resources.search_remove_recent

fun SearchScope.icon(): ImageVector = when (this) {
    SearchScope.ALL -> TablerIcons.Outlined.Search
    SearchScope.ANIME -> TablerIcons.Outlined.Movie
    SearchScope.MANGA -> TablerIcons.Outlined.Book
    SearchScope.CHARACTERS -> TablerIcons.Outlined.User
}

@Composable
fun RecentSearchChips(
    searches: List<RecentSearch>,
    onClick: (RecentSearch) -> Unit,
    onRemove: (RecentSearch) -> Unit,
    modifier: Modifier = Modifier
) {
    val responsive = ResponsiveTheme.values
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = responsive.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(responsive.smallSpacing)
    ) {
        items(searches, key = { it.id }) { search ->
            val description = stringResource(Res.string.search_recent_scope, search.query, scopeLabel(search.scope))
            val removeLabel = stringResource(Res.string.search_remove_recent, search.query)
            InputChip(
                selected = false,
                onClick = { onClick(search) },
                label = { Text(search.query, maxLines = 1) },
                leadingIcon = {
                    Icon(search.scope.icon(), contentDescription = null, modifier = Modifier.size(InputChipDefaults.IconSize))
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .size(InputChipDefaults.AvatarSize)
                            .clip(CircleShape)
                            .clickable(onClickLabel = removeLabel, role = Role.Button) { onRemove(search) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            TablerIcons.Outlined.X,
                            contentDescription = null,
                            modifier = Modifier.size(InputChipDefaults.IconSize)
                        )
                    }
                },
                border = InputChipDefaults.inputChipBorder(
                    enabled = true,
                    selected = false,
                    borderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .semantics {
                        contentDescription = description
                        customActions = listOf(
                            CustomAccessibilityAction(removeLabel) {
                                onRemove(search)
                                true
                            }
                        )
                    }
            )
        }
    }
}
