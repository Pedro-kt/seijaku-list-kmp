package com.yumedev.seijakulistkmp.features.achievements.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserAchievementsWithProgressUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserLevelUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class AchievementsViewModel(
    private val repository: AchievementsRepository,
    private val getUserAchievementsWithProgressUseCase: GetUserAchievementsWithProgressUseCase,
    private val getUserLevelUseCase: GetUserLevelUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getCurrentProfileUseCase: GetCurrentProfileUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AchievementsState())
    val state: StateFlow<AchievementsState> = _state.asStateFlow()

    private val _events = Channel<AchievementsEvent>()
    val events: Flow<AchievementsEvent> = _events.receiveAsFlow()

    init {
        loadAchievements()
    }

    private suspend fun getUserId(): String {
        val firebaseUser = getCurrentUserUseCase().first()
        return if (firebaseUser != null) {
            firebaseUser.uid
        } else {
            val profile = getCurrentProfileUseCase().first()
            profile?.id?.toString() ?: "1"
        }
    }

    fun loadAchievements() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // NOTE: seedAchievementsIfNeeded() is already called during Firestore sync on login
                // Calling it here every time causes the achievements table to be reininserted,
                // which breaks the user_achievements join

                val userId = getUserId()
                // NOTE: initializeUserAchievements() is called only during Firestore sync, not every time the screen loads
                // This prevents race conditions and overwriting achievements with incorrect state

                // Load achievements
                val categories = repository.getAllCategories().first()

                val userLevel = getUserLevelUseCase(userId).firstOrNull()

                val achievements = withTimeoutOrNull(5000L) {
                    getUserAchievementsWithProgressUseCase(userId).firstOrNull()
                } ?: emptyList()

                val unlockedCount = achievements.count { it.isUnlocked }

                val sorted = achievements.sortedWith(
                    compareBy<com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement>(
                        { !it.isUnlocked },
                        { it.achievement.categoryId },
                        { it.achievement.order }
                    )
                )

                _state.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        userLevel = userLevel,
                        categories = categories,
                        achievements = sorted,
                        filteredAchievements = sorted
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error loading achievements"
                    )
                }
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        _state.update { currentState ->
            val filtered = if (categoryId == null) {
                currentState.achievements
            } else {
                currentState.achievements.filter { userAchievement ->
                    userAchievement.achievement.categoryId == categoryId
                }
            }

            currentState.copy(
                selectedCategoryId = categoryId,
                filteredAchievements = filtered
            )
        }
    }

    fun retry() {
        loadAchievements()
    }
}
