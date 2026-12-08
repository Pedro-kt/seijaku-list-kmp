package com.yumedev.seijakulistkmp.features.achievements.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserAchievementDto
import com.yumedev.seijakulistkmp.features.achievements.data.remote.dto.UserLevelDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

class FirestoreAchievementsDataSource {

    private val usersCollection get() = Firebase.firestore.collection("users")

    private fun getAchievementsCollection(uid: String) =
        usersCollection.document(uid).collection("achievements")

    suspend fun saveAchievement(uid: String, achievement: UserAchievementDto): Result<Unit> {
        return try {
            val docRef = getAchievementsCollection(uid).document(achievement.achievementId)

            val achievementToSave = achievement.copy(
                syncedAt = Clock.System.now().toEpochMilliseconds()
            )

            docRef.set(achievementToSave)
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to save achievement to Firestore: ${e.message}"))
        }
    }

    suspend fun deleteAchievement(uid: String, achievementId: String): Result<Unit> {
        return try {
            getAchievementsCollection(uid).document(achievementId).delete()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to delete achievement from Firestore: ${e.message}"))
        }
    }

    suspend fun getAchievement(uid: String, achievementId: String): Result<UserAchievementDto?> {
        return try {
            val document = getAchievementsCollection(uid).document(achievementId).get()
            val achievement = if (document.exists) {
                document.data<UserAchievementDto>()
            } else {
                null
            }
            Result.Success(achievement)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to get achievement from Firestore: ${e.message}"))
        }
    }

    suspend fun getAllAchievements(uid: String): Result<List<UserAchievementDto>> {
        return try {
            val snapshot = getAchievementsCollection(uid).get()
            val achievements = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.data<UserAchievementDto>()
                } catch (e: Exception) {
                    println("Error parsing achievement: ${e.message}")
                    null
                }
            }
            Result.Success(achievements)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to get all achievements from Firestore: ${e.message}"))
        }
    }

    fun observeAchievements(uid: String): Flow<List<UserAchievementDto>> {
        return getAchievementsCollection(uid)
            .snapshots
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.data<UserAchievementDto>()
                    } catch (e: Exception) {
                        println("Error parsing achievement: ${e.message}")
                        null
                    }
                }
            }
            .catch { e ->
                println("Error observing achievements: ${e.message}")
                emit(emptyList())
            }
    }

    suspend fun saveUserLevel(uid: String, userLevel: UserLevelDto): Result<Unit> {
        return try {
            val docRef = usersCollection.document(uid).collection("user_level").document("current")
            docRef.set(userLevel)
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to save user level to Firestore: ${e.message}"))
        }
    }

    suspend fun getUserLevel(uid: String): Result<UserLevelDto?> {
        return try {
            val document = usersCollection.document(uid).collection("user_level").document("current").get()
            val userLevel = if (document.exists) {
                document.data<UserLevelDto>()
            } else {
                null
            }
            Result.Success(userLevel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to get user level from Firestore: ${e.message}"))
        }
    }
}
