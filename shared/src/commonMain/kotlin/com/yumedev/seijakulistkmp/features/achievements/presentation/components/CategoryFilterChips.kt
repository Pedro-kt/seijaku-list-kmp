package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.CategoryProgress
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.categoryLabel
import com.yumedev.seijakulistkmp.ui.components.ExpressiveFilterChip
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_category_all
import seijakulistkmp.shared.generated.resources.achievements_count

private data class FilterOption(
    val id: String?,
    val label: String,
    val progress: CategoryProgress
)

@Composable
fun CategoryFilterChips(
    categories: List<AchievementCategory>,
    progressByCategory: Map<String, CategoryProgress>,
    totalProgress: CategoryProgress,
    selectedCategoryId: String?,
    onCategorySelected: (String?) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val options = buildList {
        add(FilterOption(null, stringResource(Res.string.achievements_category_all), totalProgress))
        categories.forEach { category ->
            add(
                FilterOption(
                    id = category.id,
                    label = categoryLabel(category.id),
                    progress = progressByCategory[category.id] ?: CategoryProgress(0, 0)
                )
            )
        }
    }

    LazyRow(
        modifier = modifier.selectableGroup(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = options, key = { it.id ?: "all" }) { option ->
            val selected = option.id == selectedCategoryId
            ExpressiveFilterChip(
                selected = selected,
                onClick = { onCategorySelected(option.id) },
                label = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(
                            text = stringResource(Res.string.achievements_count, option.progress.unlocked, option.progress.total),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            )
        }
    }
}
