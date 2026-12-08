package com.yumedev.seijakulistkmp.features.achievements.data

import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Metric
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RequirementEngineTest {

    private val engine = RequirementEngine()

    @Test
    fun `counter unlocks at the target`() {
        val requirement = AchievementRequirement.Counter(Metric.EPISODES_WATCHED, 100)
        assertFalse(engine.evaluate(requirement, UserMetrics("u", episodesWatched = 99)))
        assertTrue(engine.evaluate(requirement, UserMetrics("u", episodesWatched = 100)))
    }

    @Test
    fun `studio marathoner needs three completed titles of one studio`() {
        val requirement = AchievementRequirement.Counter(Metric.STUDIO_COMPLETION, 3)
        val oneStudio = UserMetrics("u", studioCompletions = mapOf("Madhouse" to 3, "Bones" to 1))
        val spread = UserMetrics("u", studioCompletions = mapOf("Madhouse" to 2, "Bones" to 2, "Mappa" to 2))
        assertTrue(engine.evaluate(requirement, oneStudio))
        assertEquals(3, engine.getCurrentValue(requirement, oneStudio))
        assertFalse(engine.evaluate(requirement, spread))
    }

    @Test
    fun `variety ignores repeating`() {
        val requirement = AchievementRequirement.Counter(Metric.ALL_STATUSES_USED, 5)
        val withRepeating = UserMetrics("u", usedStatuses = setOf("CURRENT", "COMPLETED", "PAUSED", "DROPPED", "REPEATING"))
        val allFive = UserMetrics("u", usedStatuses = setOf("CURRENT", "COMPLETED", "PAUSED", "DROPPED", "PLANNING"))
        assertFalse(engine.evaluate(requirement, withRepeating))
        assertEquals(4, engine.getCurrentValue(requirement, withRepeating))
        assertTrue(engine.evaluate(requirement, allFive))
    }

    @Test
    fun `special media any needs one of the ids`() {
        val requirement = AchievementRequirement.SpecialMedia(listOf(5680, 7791, 9617), AchievementRequirement.MediaCondition.ANY)
        assertEquals(1, engine.targetValue(requirement))
        assertFalse(engine.evaluate(requirement, UserMetrics("u", mediaIds = setOf(1, 2))))
        assertTrue(engine.evaluate(requirement, UserMetrics("u", mediaIds = setOf(7791))))
    }

    @Test
    fun `special media all needs every id`() {
        val requirement = AchievementRequirement.SpecialMedia(listOf(1, 2), AchievementRequirement.MediaCondition.ALL)
        assertEquals(2, engine.targetValue(requirement))
        assertFalse(engine.evaluate(requirement, UserMetrics("u", mediaIds = setOf(1))))
        assertTrue(engine.evaluate(requirement, UserMetrics("u", mediaIds = setOf(1, 2))))
    }

    @Test
    fun `diversity counts unique values`() {
        val requirement = AchievementRequirement.Diversity(AchievementRequirement.DiversityMetric.GENRES_WATCHED, 5)
        val metrics = UserMetrics("u", uniqueGenres = setOf("a", "b", "c", "d", "e"))
        assertTrue(engine.evaluate(requirement, metrics))
    }

    @Test
    fun `marathon first episode unlocks with one episode`() {
        val requirement = AchievementRequirement.Counter(Metric.EPISODES_WATCHED, 1)
        assertTrue(engine.evaluate(requirement, UserMetrics("u", episodesWatched = 1)))
    }
}
