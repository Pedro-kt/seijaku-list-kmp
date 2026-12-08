package com.yumedev.seijakulistkmp.features.achievements.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserLevelDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.Source
import dev.gitlive.firebase.firestore.firestore
import kotlin.coroutines.cancellation.CancellationException

class FirestoreAchievementsDataSource {

    private val usersCollection get() = Firebase.firestore.collection("users")

    private fun achievementsCollection(uid: String) =
        usersCollection.document(uid).collection("achievements")

    private fun levelDocument(uid: String) =
        usersCollection.document(uid).collection("user_level").document("current")

    suspend fun fetchAllFromServer(uid: String): Result<List<UserAchievementDto>> {
        return try {
            val snapshot = achievementsCollection(uid).get(Source.SERVER)
            val achievements = snapshot.documents.mapNotNull { document ->
                try {
                    document.data<UserAchievementDto>()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
            Result.Success(achievements)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to read achievements from server: ${e.message}"))
        }
    }

    suspend fun upload(
        uid: String,
        achievements: List<UserAchievementDto>,
        level: UserLevelDto
    ): Result<Unit> {
        return try {
            val batch = Firebase.firestore.batch()
            achievements.forEach { achievement ->
                batch.set(achievementsCollection(uid).document(achievement.achievementId), achievement)
            }
            batch.set(levelDocument(uid), level)
            batch.commit()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to upload achievements: ${e.message}"))
        }
    }
}
