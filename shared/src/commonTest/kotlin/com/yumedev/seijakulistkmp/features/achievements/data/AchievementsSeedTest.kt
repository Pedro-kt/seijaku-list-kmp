package com.yumedev.seijakulistkmp.features.achievements.data

import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsSeed
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainOrNull
import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AchievementsSeedTest {

    private val achievements = AchievementsSeed.achievements

    @Test
    fun `catalog has 41 achievements with unique ids`() {
        assertEquals(41, achievements.size)
        assertEquals(achievements.size, achievements.map { it.id }.toSet().size)
    }

    @Test
    fun `every achievement parses`() {
        val broken = achievements.filter { it.toDomainOrNull() == null }.map { it.id }
        assertTrue(broken.isEmpty(), "No parsean: $broken")
    }

    @Test
    fun `every achievement belongs to a seeded category`() {
        val categoryIds = AchievementsSeed.categories.map { it.id }.toSet()
        val orphans = achievements.filter { it.categoryId !in categoryIds }.map { it.id }
        assertTrue(orphans.isEmpty(), "Sin categoria: $orphans")
    }

    @Test
    fun `total points reach the max level`() {
        val total = achievements.sumOf { it.points }
        assertEquals(1525, total)
        assertEquals(UserLevelCalculator.MAX_LEVEL, UserLevelCalculator.calculateLevel(total))
    }
}
