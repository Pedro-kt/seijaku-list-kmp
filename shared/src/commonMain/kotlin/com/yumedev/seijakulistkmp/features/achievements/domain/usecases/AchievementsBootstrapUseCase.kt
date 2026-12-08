package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.core.analytics.AnalyticsManager
import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.remote.AchievementsCloudSync
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsEvaluator
import kotlin.coroutines.cancellation.CancellationException

class AchievementsBootstrapUseCase(
    private val store: AchievementsLocalStore,
    private val writeLock: AchievementsWriteLock,
    private val evaluator: AchievementsEvaluator,
    private val cloudSync: AchievementsCloudSync,
    private val featureFlag: AchievementsFeatureFlag,
    private val analytics: AnalyticsManager
) {
    suspend operator fun invoke() {
        try {
            writeLock.withLock { store.seedCatalog() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            analytics.logError(e, mapOf("context" to "achievements_seed"))
        }
        evaluator.start()
        try {
            featureFlag.refresh()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            analytics.logError(e, mapOf("context" to "achievements_flag"))
        }
    }

    fun onAppForeground() {
        if (featureFlag.enabled.value) cloudSync.requestSync()
    }
}
