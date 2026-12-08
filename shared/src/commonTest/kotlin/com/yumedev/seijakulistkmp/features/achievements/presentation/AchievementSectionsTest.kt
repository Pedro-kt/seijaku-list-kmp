package com.yumedev.seijakulistkmp.features.achievements.presentation

import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTier
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.AchievementSectionType
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.CategoryProgress
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.buildAchievementSections
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.categoryProgress
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AchievementSectionsTest {

    @Test
    fun `sections follow unlocked, in progress, locked order`() {
        val sections = buildAchievementSections(
            listOf(
                userAchievement("locked"),
                userAchievement("unlocked", unlockedAt = 100),
                userAchievement("progress", progress = 0.5f)
            )
        )

        assertEquals(
            listOf(AchievementSectionType.UNLOCKED, AchievementSectionType.IN_PROGRESS, AchievementSectionType.LOCKED),
            sections.map { it.type }
        )
    }

    @Test
    fun `empty sections are omitted`() {
        val sections = buildAchievementSections(listOf(userAchievement("locked")))

        assertEquals(listOf(AchievementSectionType.LOCKED), sections.map { it.type })
    }

    @Test
    fun `in progress is sorted by progress descending`() {
        val sections = buildAchievementSections(
            listOf(
                userAchievement("low", progress = 0.2f),
                userAchievement("high", progress = 0.9f),
                userAchievement("mid", progress = 0.5f)
            )
        )

        assertEquals(listOf("high", "mid", "low"), sections.single().items.map { it.achievement.id })
    }

    @Test
    fun `unlocked is sorted by most recent first`() {
        val sections = buildAchievementSections(
            listOf(
                userAchievement("old", unlockedAt = 100),
                userAchievement("new", unlockedAt = 300),
                userAchievement("middle", unlockedAt = 200)
            )
        )

        assertEquals(listOf("new", "middle", "old"), sections.single().items.map { it.achievement.id })
    }

    @Test
    fun `locked follows category order and then catalog order`() {
        val sections = buildAchievementSections(
            achievements = listOf(
                userAchievement("b2", categoryId = "b", order = 2),
                userAchievement("a1", categoryId = "a", order = 1),
                userAchievement("b1", categoryId = "b", order = 1)
            ),
            categoryOrder = mapOf("b" to 0, "a" to 1)
        )

        assertEquals(listOf("b1", "b2", "a1"), sections.single().items.map { it.achievement.id })
    }

    @Test
    fun `hidden secret with progress stays in locked`() {
        val sections = buildAchievementSections(
            listOf(userAchievement("secret", progress = 0.5f, isSecret = true))
        )

        assertEquals(AchievementSectionType.LOCKED, sections.single().type)
    }

    @Test
    fun `unlocked secret goes to unlocked`() {
        val sections = buildAchievementSections(
            listOf(userAchievement("secret", unlockedAt = 100, isSecret = true))
        )

        assertEquals(AchievementSectionType.UNLOCKED, sections.single().type)
    }

    @Test
    fun `every achievement appears exactly once`() {
        val input = listOf(
            userAchievement("a"),
            userAchievement("b", progress = 0.3f),
            userAchievement("c", unlockedAt = 10),
            userAchievement("d", progress = 1f, unlockedAt = 20)
        )

        val ids = buildAchievementSections(input).flatMap { section -> section.items.map { it.achievement.id } }

        assertEquals(input.map { it.achievement.id }.sorted(), ids.sorted())
    }

    @Test
    fun `category progress counts unlocked and total per category`() {
        val progress = categoryProgress(
            listOf(
                userAchievement("a1", categoryId = "a", unlockedAt = 1),
                userAchievement("a2", categoryId = "a"),
                userAchievement("b1", categoryId = "b")
            )
        )

        assertEquals(CategoryProgress(unlocked = 1, total = 2), progress["a"])
        assertEquals(CategoryProgress(unlocked = 0, total = 1), progress["b"])
        assertTrue(progress["c"] == null)
    }

    private fun userAchievement(
        id: String,
        categoryId: String = "explorador",
        order: Int = 0,
        progress: Float = 0f,
        unlockedAt: Long? = null,
        isSecret: Boolean = false
    ) = UserAchievement(
        id = 0L,
        userId = "user",
        achievement = Achievement(
            id = id,
            categoryId = categoryId,
            nameKey = id,
            descriptionKey = id,
            iconName = id,
            shapeName = "circle",
            tier = AchievementTier.BRONZE,
            points = 10,
            isSecret = isSecret,
            isTemporal = false,
            temporalStartDate = null,
            temporalEndDate = null,
            requirement = AchievementRequirement.Counter(AchievementRequirement.Metric.TOTAL_ENTRIES, 10),
            order = order
        ),
        currentValue = 0,
        targetValue = 10,
        isUnlocked = unlockedAt != null,
        unlockedAt = unlockedAt?.let { Instant.fromEpochSeconds(it) },
        lastCheckedAt = Instant.fromEpochSeconds(0),
        progress = progress
    )
}
