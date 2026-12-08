package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement

enum class AchievementSectionType {
    UNLOCKED,
    IN_PROGRESS,
    LOCKED
}

data class AchievementSection(
    val type: AchievementSectionType,
    val items: List<UserAchievement>
)

data class CategoryProgress(
    val unlocked: Int,
    val total: Int
)

val UserAchievement.isInProgress: Boolean
    get() = !isUnlocked && !isHidden && progress > 0f

fun buildAchievementSections(
    achievements: List<UserAchievement>,
    categoryOrder: Map<String, Int> = emptyMap()
): List<AchievementSection> {
    val catalogOrder = compareBy<UserAchievement>(
        { categoryOrder[it.achievement.categoryId] ?: Int.MAX_VALUE },
        { it.achievement.order }
    )
    val (unlocked, pending) = achievements.partition { it.isUnlocked }
    val (inProgress, locked) = pending.partition { it.isInProgress }

    return listOf(
        AchievementSection(
            type = AchievementSectionType.UNLOCKED,
            items = unlocked.sortedWith(compareByDescending<UserAchievement> { it.unlockedAt }.then(catalogOrder))
        ),
        AchievementSection(
            type = AchievementSectionType.IN_PROGRESS,
            items = inProgress.sortedWith(compareByDescending<UserAchievement> { it.progress }.then(catalogOrder))
        ),
        AchievementSection(
            type = AchievementSectionType.LOCKED,
            items = locked.sortedWith(catalogOrder)
        )
    ).filter { it.items.isNotEmpty() }
}

fun categoryProgress(achievements: List<UserAchievement>): Map<String, CategoryProgress> =
    achievements
        .groupBy { it.achievement.categoryId }
        .mapValues { (_, items) -> CategoryProgress(unlocked = items.count { it.isUnlocked }, total = items.size) }
