package com.yumedev.seijakulistkmp.features.achievements.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsEvents
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsEvaluator
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.AchievementsBootstrapUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.ObserveAchievementsSummaryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalCoroutinesApi::class)
class AchievementsViewModel(
    private val repository: AchievementsRepository,
    private val userIdProvider: AchievementsUserIdProvider,
    private val featureFlag: AchievementsFeatureFlag,
    private val bootstrap: AchievementsBootstrapUseCase,
    private val evaluator: AchievementsEvaluator,
    analytics: AnalyticsManager
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val selectedCategoryId = MutableStateFlow<String?>(null)

    private val content: Flow<AchievementsContent> = reloadTrigger.flatMapLatest {
        userIdProvider.userId.flatMapLatest { userId ->
            combine(
                repository.getUserLevel(userId),
                repository.getUserAchievements(userId),
                repository.getAllCategories()
            ) { level, achievements, categories ->
                if (achievements.isEmpty()) {
                    AchievementsContent.Empty
                } else {
                    AchievementsContent.Ready(
                        userLevel = level ?: ObserveAchievementsSummaryUseCase.emptyLevel(userId, achievements.size),
                        categories = categories.filter { it.id !in HIDDEN_CATEGORIES },
                        achievements = achievements.sortedWith(DISPLAY_ORDER)
                    )
                }
            }
        }
            .onStart<AchievementsContent> { emit(AchievementsContent.Loading) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(AchievementsContent.Error)
            }
    }

    val state: StateFlow<AchievementsState> = combine(
        content,
        selectedCategoryId,
        featureFlag.enabled
    ) { content, categoryId, enabled ->
        val visibleCategory = categoryId?.takeIf { id ->
            content !is AchievementsContent.Ready || content.categories.any { it.id == id }
        }
        AchievementsState(content = content, selectedCategoryId = visibleCategory, isEnabled = enabled)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AchievementsState())

    init {
        analytics.logEvent(AnalyticsEvents.ACHIEVEMENTS_SCREEN_VIEW)
    }

    fun selectCategory(categoryId: String?) {
        selectedCategoryId.update { categoryId }
    }

    fun retry() {
        viewModelScope.launch {
            try {
                bootstrap()
                evaluator.evaluateNow(userIdProvider.current())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Unit
            }
            reloadTrigger.update { it + 1 }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        val HIDDEN_CATEGORIES = setOf("especiales")
        val DISPLAY_ORDER = compareBy<UserAchievement>(
            { !it.isUnlocked },
            { it.achievement.categoryId },
            { it.achievement.order }
        )
    }
}
