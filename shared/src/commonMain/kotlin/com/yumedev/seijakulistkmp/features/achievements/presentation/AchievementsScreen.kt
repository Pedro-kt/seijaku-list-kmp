package com.yumedev.seijakulistkmp.features.achievements.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementCard
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.AchievementDetailDialog
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.CategoryTabs
import com.yumedev.seijakulistkmp.features.achievements.presentation.components.LevelIndicator
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.ArrowLeft
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_back
import seijakulistkmp.shared.generated.resources.achievements_empty_category
import seijakulistkmp.shared.generated.resources.achievements_empty_message
import seijakulistkmp.shared.generated.resources.achievements_error_message
import seijakulistkmp.shared.generated.resources.achievements_retry
import seijakulistkmp.shared.generated.resources.achievements_title

class AchievementsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<AchievementsViewModel>()
        val state by viewModel.state.collectAsState()
        var selectedAchievementId by rememberSaveable { mutableStateOf<String?>(null) }

        LaunchedEffect(state.isEnabled) {
            if (!state.isEnabled) navigator.pop()
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(Res.string.achievements_title),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = TablerIcons.Outlined.ArrowLeft,
                                contentDescription = stringResource(Res.string.achievements_back)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopCenter
            ) {
                when (state.content) {
                    AchievementsContent.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    AchievementsContent.Error -> MessageWithRetry(
                        message = Res.string.achievements_error_message,
                        isError = true,
                        onRetry = viewModel::retry
                    )

                    AchievementsContent.Empty -> MessageWithRetry(
                        message = Res.string.achievements_empty_message,
                        isError = false,
                        onRetry = viewModel::retry
                    )

                    is AchievementsContent.Ready -> AchievementsList(
                        state = state,
                        onCategorySelected = viewModel::selectCategory,
                        onAchievementClick = { selectedAchievementId = it }
                    )
                }
            }
        }

        val selectedAchievement = selectedAchievementId?.let { id ->
            state.achievements.firstOrNull { it.achievement.id == id }
        }
        selectedAchievement?.let { achievement ->
            AchievementDetailDialog(
                userAchievement = achievement,
                onDismiss = { selectedAchievementId = null }
            )
        }
    }
}

@Composable
private fun AchievementsList(
    state: AchievementsState,
    onCategorySelected: (String?) -> Unit,
    onAchievementClick: (String) -> Unit
) {
    val contentModifier = Modifier
        .fillMaxWidth()
        .widthIn(max = MAX_CONTENT_WIDTH)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.userLevel?.let { userLevel ->
            item(key = "level") {
                LevelIndicator(
                    userLevel = userLevel,
                    unlockedCount = state.unlockedCount,
                    totalCount = state.totalCount,
                    levelProgress = state.levelProgress,
                    modifier = contentModifier.padding(horizontal = 16.dp)
                )
            }
        }

        item(key = "tabs") {
            CategoryTabs(
                categories = state.categories,
                selectedCategoryId = state.selectedCategoryId,
                onCategorySelected = onCategorySelected,
                modifier = contentModifier
            )
        }

        items(
            items = state.filteredAchievements,
            key = { it.achievement.id }
        ) { userAchievement ->
            AchievementCard(
                userAchievement = userAchievement,
                onClick = { onAchievementClick(userAchievement.achievement.id) },
                modifier = contentModifier.padding(horizontal = 16.dp)
            )
        }

        if (state.filteredAchievements.isEmpty()) {
            item(key = "empty_category") {
                Text(
                    text = stringResource(Res.string.achievements_empty_category),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = contentModifier.padding(32.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageWithRetry(
    message: StringResource,
    isError: Boolean,
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = MAX_CONTENT_WIDTH)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(onClick = onRetry) {
                Text(stringResource(Res.string.achievements_retry))
            }
        }
    }
}

private val MAX_CONTENT_WIDTH: Dp = 640.dp
