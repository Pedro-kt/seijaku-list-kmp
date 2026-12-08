package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.remote.AchievementsCloudSync
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsEvaluator
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlin.coroutines.cancellation.CancellationException

class SyncAchievementsWithFirestoreUseCase(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val store: AchievementsLocalStore,
    private val writeLock: AchievementsWriteLock,
    private val cloudSync: AchievementsCloudSync,
    private val evaluator: AchievementsEvaluator,
    private val featureFlag: AchievementsFeatureFlag
) {
    suspend operator fun invoke(): Result<Unit> {
        val user = getCurrentUser().first()
        if (user == null || user.isAnonymous) {
            return Result.Failure(Exception("User not authenticated"))
        }
        if (!featureFlag.enabled.value) return Result.Success(Unit)

        val uid = user.uid
        return try {
            writeLock.withLock {
                store.seedCatalog()
                store.mergeGuestInto(uid, store.catalog(), Clock.System.now().toEpochMilliseconds())
            }
            val result = cloudSync.sync(uid)
            evaluator.evaluateNow(uid)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }
}
