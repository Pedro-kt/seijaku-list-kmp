package com.yumedev.seijakulistkmp.features.achievements.presentation

sealed class AchievementsEvent {
    data object NavigateBack : AchievementsEvent()
    data class ShowAchievementUnlocked(
        val achievementId: String,
        val achievementName: String,
        val points: Int
    ) : AchievementsEvent()
    data class ShowError(val message: String) : AchievementsEvent()
}
