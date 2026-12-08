package com.yumedev.seijakulistkmp.features.achievements.presentation

import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsSeed
import com.yumedev.seijakulistkmp.features.achievements.data.mappers.toDomainOrNull
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.presentation.utils.requirementRule
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AchievementRequirementTextTest {

    private val catalog = AchievementsSeed.achievements.mapNotNull { it.toDomainOrNull() }

    @Test
    fun `every counter and diversity achievement has a rule text`() {
        val missing = catalog
            .filter { it.requirement is AchievementRequirement.Counter || it.requirement is AchievementRequirement.Diversity }
            .filter { requirementRule(it.requirement) == null }
            .map { it.id }

        assertTrue(missing.isEmpty(), "Sin texto de requisito: $missing")
    }

    @Test
    fun `special media achievements have no rule text`() {
        catalog
            .filter { it.requirement is AchievementRequirement.SpecialMedia }
            .forEach { assertNull(requirementRule(it.requirement), it.id) }
    }
}
