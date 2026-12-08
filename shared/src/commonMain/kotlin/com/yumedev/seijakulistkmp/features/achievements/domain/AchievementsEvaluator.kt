package com.yumedev.seijakulistkmp.features.achievements.domain

import com.yumedev.seijakulistkmp.core.analytics.AnalyticsEvents
import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.common.ApplicationScope
import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.remote.AchievementsCloudSync
import com.yumedev.seijakulistkmp.features.achievements.domain.models.Achievement
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteEpisodeDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.coroutines.cancellation.CancellationException

@OptIn(FlowPreview::class)
class AchievementsEvaluator(
    private val applicationScope: ApplicationScope,
    private val userIdProvider: AchievementsUserIdProvider,
    private val featureFlag: AchievementsFeatureFlag,
    private val mediaListDao: MediaListDao,
    private val favoriteEpisodeDao: FavoriteEpisodeDao,
    private val metricsCalculator: MetricsCalculator,
    private val store: AchievementsLocalStore,
    private val writeLock: AchievementsWriteLock,
    private val cloudSync: AchievementsCloudSync,
    private val analytics: AnalyticsManager
) {
    private var job: Job? = null
    private val evaluatedUsers = mutableSetOf<String>()

    fun start() {
        if (job?.isActive == true) return
        job = applicationScope.launch {
            combine(
                featureFlag.enabled,
                userIdProvider.userId,
                mediaListDao.observeTableChanges(),
                favoriteEpisodeDao.observeTableChanges()
            ) { enabled, userId, _, _ -> if (enabled) userId else null }
                .debounce(DEBOUNCE_MS)
                .collectLatest { userId ->
                    if (userId != null) evaluateSafely(userId)
                }
        }
    }

    suspend fun evaluateNow(userId: String): List<Achievement> {
        if (!featureFlag.enabled.value) return emptyList()
        val catalog = store.catalog()
        if (catalog.isEmpty()) return emptyList()

        val metrics = metricsCalculator.calculateMetrics(userId)
        val now = Clock.System.now().toEpochMilliseconds()

        val outcome = writeLock.withLock evaluate@{
            if (userIdProvider.current() != userId) return@evaluate null
            val firstRun = evaluatedUsers.add(userId)
            store.applyEvaluation(userId, catalog, metrics, now) to firstRun
        } ?: return emptyList()

        val (unlocked, firstRun) = outcome
        val source = if (firstRun) SOURCE_RETROACTIVE else SOURCE_ACTION
        unlocked.forEach { achievement ->
            analytics.logEvent(
                AnalyticsEvents.ACHIEVEMENT_UNLOCKED,
                mapOf("id" to achievement.id, "tier" to achievement.tier.name, "source" to source)
            )
        }
        if (unlocked.isNotEmpty() && userId != AchievementsUserIdProvider.GUEST_USER_ID) {
            cloudSync.requestSync()
        }
        return unlocked
    }

    private suspend fun evaluateSafely(userId: String) {
        try {
            evaluateNow(userId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            analytics.logError(e, mapOf("context" to "achievements_evaluation"))
        }
    }

    companion object {
        const val DEBOUNCE_MS = 750L
        const val SOURCE_ACTION = "action"
        const val SOURCE_RETROACTIVE = "retroactive"
    }
}
