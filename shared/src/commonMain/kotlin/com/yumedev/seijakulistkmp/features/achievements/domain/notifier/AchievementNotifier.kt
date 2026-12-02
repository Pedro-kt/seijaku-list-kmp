package com.yumedev.seijakulistkmp.features.achievements.domain.notifier

import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AchievementNotifier {
    private val _unlockedAchievements = MutableSharedFlow<Achievement>(replay = 0, extraBufferCapacity = 10)
    val unlockedAchievements: SharedFlow<Achievement> = _unlockedAchievements.asSharedFlow()

    suspend fun notifyUnlocked(achievement: Achievement) {
        _unlockedAchievements.emit(achievement)
    }

    suspend fun notifyMultipleUnlocked(achievements: List<Achievement>) {
        achievements.forEach { achievement ->
            _unlockedAchievements.emit(achievement)
        }
    }
}
