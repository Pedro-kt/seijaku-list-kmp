package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.features.achievements.data.checker.AchievementChecker
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTrigger

class CheckAchievementsUseCase(
    private val achievementChecker: AchievementChecker,
    private val unlockAchievementUseCase: UnlockAchievementUseCase
) {
    suspend operator fun invoke(userId: String, trigger: AchievementTrigger): List<Achievement> {
        val achievementsToUnlock = achievementChecker.check(userId, trigger)

        val unlockedAchievements = mutableListOf<Achievement>()
        for (achievement in achievementsToUnlock) {
            val unlocked = unlockAchievementUseCase(userId, achievement)
            unlockedAchievements.add(unlocked)
        }

        return unlockedAchievements
    }
}
