package com.yumedev.seijakulistkmp.features.achievements.data

import com.yumedev.seijakulistkmp.features.achievements.FakeAchievementsDatabase
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsSeed
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AchievementsLocalStoreTest {

    private val db = FakeAchievementsDatabase()
    private val store = AchievementsLocalStore(
        achievementDao = db.achievementDao,
        achievementCategoryDao = db.categoryDao,
        userAchievementDao = db.userAchievementDao,
        userLevelDao = db.userLevelDao,
        requirementEngine = RequirementEngine()
    )
    private val user = "user"
    private val guest = AchievementsUserIdProvider.GUEST_USER_ID

    private suspend fun seeded() = store.seedCatalog().let { store.catalog() }

    @Test
    fun `seeding an empty catalog creates every achievement`() = runTest {
        val catalog = seeded()
        assertEquals(AchievementsSeed.achievements.size, catalog.size)
        assertEquals(AchievementsSeed.categories.size, db.categories.value.size)
    }

    @Test
    fun `seeding twice changes nothing and keeps user progress`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 1), now = 10)
        val before = db.rows(user)

        store.seedCatalog()
        store.applyEvaluation(user, store.catalog(), UserMetrics(user, totalEntries = 1), now = 20)

        assertEquals(before.filter { it.isUnlocked }, db.rows(user).filter { it.isUnlocked })
        assertEquals(catalog.size, db.rows(user).size)
    }

    @Test
    fun `seeding prunes achievements that no longer exist`() = runTest {
        val obsolete = AchievementsSeed.achievements.first().copy(id = "completion_franchise", tier = "MYTHIC")
        db.achievementDao.insertAchievements(listOf(obsolete))
        seeded()
        assertFalse("completion_franchise" in db.achievements.value)
    }

    @Test
    fun `retroactive evaluation unlocks what the list already deserves`() = runTest {
        val catalog = seeded()
        val unlocked = store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 50, completedCount = 50), now = 10)

        val ids = unlocked.map { it.id }.toSet()
        assertTrue("explorer_first" in ids)
        assertTrue("explorer_dedicated" in ids)
        assertFalse("explorer_expert" in ids)

        val level = db.levels.value.getValue(user)
        val expectedPoints = unlocked.sumOf { it.points }
        assertEquals(expectedPoints, level.totalPoints)
        assertEquals(unlocked.size, level.achievementsUnlocked)
    }

    @Test
    fun `second evaluation with the same metrics unlocks nothing`() = runTest {
        val catalog = seeded()
        val metrics = UserMetrics(user, totalEntries = 10)
        store.applyEvaluation(user, catalog, metrics, now = 10)
        val second = store.applyEvaluation(user, catalog, metrics, now = 20)
        assertTrue(second.isEmpty())
    }

    @Test
    fun `progress follows the list when entries are removed and restored`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 30), now = 10)
        assertEquals(30, db.row(user, "explorer_expert").currentValue)

        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 29), now = 20)
        assertEquals(29, db.row(user, "explorer_expert").currentValue)

        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 30), now = 30)
        assertEquals(30, db.row(user, "explorer_expert").currentValue)
    }

    @Test
    fun `concurrent evaluations unlock once and add points once`() = runTest {
        val catalog = seeded()
        val metrics = UserMetrics(user, totalEntries = 1)
        val results = listOf(
            async { store.applyEvaluation(user, catalog, metrics, now = 10) },
            async { store.applyEvaluation(user, catalog, metrics, now = 10) }
        ).awaitAll()

        assertEquals(1, results.flatten().count { it.id == "explorer_first" })
        val points = catalog.first { it.id == "explorer_first" }.points
        assertEquals(points, db.levels.value.getValue(user).totalPoints)
    }

    @Test
    fun `many unlocks at once are applied in a single evaluation`() = runTest {
        val catalog = seeded()
        val metrics = UserMetrics(
            user,
            totalEntries = 500,
            completedCount = 500,
            ratingsGiven = 100,
            episodesWatched = 10000,
            chaptersRead = 1000
        )
        val unlocked = store.applyEvaluation(user, catalog, metrics, now = 10)
        assertTrue(unlocked.size >= 15)
        assertEquals(unlocked.size, db.levels.value.getValue(user).achievementsUnlocked)
    }

    @Test
    fun `level uses the spec table`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 100), now = 10)
        assertEquals(90, db.levels.value.getValue(user).totalPoints)
        assertEquals(1, db.levels.value.getValue(user).currentLevel)

        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 500), now = 20)
        assertEquals(190, db.levels.value.getValue(user).totalPoints)
        assertEquals(2, db.levels.value.getValue(user).currentLevel)
    }

    @Test
    fun `unlocked achievements are never locked again`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 1), now = 10)
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 0), now = 20)
        assertTrue(db.row(user, "explorer_first").isUnlocked)
    }

    @Test
    fun `guest achievements merge into the account`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(guest, catalog, UserMetrics(guest, totalEntries = 1, ratingsGiven = 1), now = 100)
        store.applyEvaluation(user, catalog, UserMetrics(user, episodesWatched = 1, completedCount = 1), now = 200)

        store.mergeGuestInto(user, catalog, now = 300)

        val unlocked = db.rows(user).filter { it.isUnlocked }.map { it.achievementId }.toSet()
        assertTrue(setOf("explorer_first", "critic_first", "marathon_first_ep", "completion_first").all { it in unlocked })
        assertTrue(db.rows(guest).isEmpty())
        assertEquals(100L, db.row(user, "explorer_first").unlockedAt)
    }

    @Test
    fun `guest merge keeps the earliest unlock date`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(guest, catalog, UserMetrics(guest, totalEntries = 1), now = 50)
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 1), now = 200)

        store.mergeGuestInto(user, catalog, now = 300)

        assertEquals(50L, db.row(user, "explorer_first").unlockedAt)
        assertTrue(db.row(user, "explorer_first").needsSync)
    }

    @Test
    fun `remote merge keeps the earliest date and marks local only unlocks for upload`() = runTest {
        val catalog = seeded()
        store.applyEvaluation(user, catalog, UserMetrics(user, totalEntries = 1, ratingsGiven = 1), now = 500)
        db.userAchievementDao.markUploaded(db.rows(user).map { it.id })

        val remote = listOf(
            UserAchievementDto(achievementId = "explorer_first", isUnlocked = true, unlockedAt = 100),
            UserAchievementDto(achievementId = "marathon_first_ep", isUnlocked = true, unlockedAt = 200),
            UserAchievementDto(achievementId = "unknown_id", isUnlocked = true, unlockedAt = 1)
        )
        store.mergeRemote(user, remote, catalog, now = 600)

        assertEquals(100L, db.row(user, "explorer_first").unlockedAt)
        assertFalse(db.row(user, "explorer_first").needsSync)
        assertTrue(db.row(user, "marathon_first_ep").isUnlocked)
        assertEquals(200L, db.row(user, "marathon_first_ep").unlockedAt)
        assertTrue(db.row(user, "critic_first").needsSync)
    }
}
