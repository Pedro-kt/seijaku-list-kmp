package com.yumedev.seijakulistkmp.features.achievements.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementCategory
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.*

@Composable
fun CategoryTabs(
    categories: List<AchievementCategory>,
    selectedCategoryId: String?,
    onCategorySelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val allTab = "all"
    val tabs = listOf(allTab) + categories.map { it.id }
    val selectedIndex = if (selectedCategoryId == null) {
        0
    } else {
        tabs.indexOf(selectedCategoryId).coerceAtLeast(0)
    }

    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        edgePadding = 16.dp,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        Tab(
            selected = selectedCategoryId == null,
            onClick = { onCategorySelected(null) },
            text = {
                Text(
                    text = stringResource(Res.string.achievements_category_all),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selectedCategoryId == null) FontWeight.Bold else FontWeight.Normal
                )
            }
        )

        categories.forEach { category ->
            Tab(
                selected = selectedCategoryId == category.id,
                onClick = { onCategorySelected(category.id) },
                text = {
                    val categoryName = when (category.id) {
                        "explorador" -> stringResource(Res.string.achievements_category_explorador)
                        "maratonista" -> stringResource(Res.string.achievements_category_maratonista)
                        "completista" -> stringResource(Res.string.achievements_category_completista)
                        "critico" -> stringResource(Res.string.achievements_category_critico)
                        "especiales" -> stringResource(Res.string.achievements_category_especiales)
                        else -> category.id
                    }
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selectedCategoryId == category.id) FontWeight.Bold else FontWeight.Normal
                    )
                }
            )
        }
    }
}
