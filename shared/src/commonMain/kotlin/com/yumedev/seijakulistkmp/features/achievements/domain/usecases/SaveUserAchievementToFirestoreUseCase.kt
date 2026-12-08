package com.yumedev.seijakulistkmp.features.achievements.domain.usecases

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.remote.mapper.toDto
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock

class SaveUserAchievementToFirestoreUseCase(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val userAchievementDao: UserAchievementDao,
    private val firestoreDataSource: FirestoreAchievementsDataSource
) {
    suspend operator fun invoke(achievementId: String): Result<Unit> {
        val currentUser = getCurrentUser().first()
            ?: return Result.Failure(Exception("User not authenticated"))

        val uid = currentUser.uid

        val userAchievement = userAchievementDao.getUserAchievement(uid, achievementId)
            ?: return Result.Failure(Exception("Achievement not found locally"))

        val dto = userAchievement.toDto()
        val saveResult = firestoreDataSource.saveAchievement(uid, dto)

        if (saveResult is Result.Success) {
            val updatedEntity = userAchievement.copy(
                isSynced = true,
                needsSync = false,
                updatedAt = Clock.System.now().toEpochMilliseconds()
            )
            userAchievementDao.updateUserAchievement(updatedEntity)
        }

        return saveResult
    }
}
