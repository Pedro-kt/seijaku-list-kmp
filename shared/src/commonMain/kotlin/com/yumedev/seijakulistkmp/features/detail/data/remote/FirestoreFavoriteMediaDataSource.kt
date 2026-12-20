package com.yumedev.seijakulistkmp.features.detail.data.remote

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.detail.data.remote.dto.FavoriteMediaDto
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.datetime.Clock

class FirestoreFavoriteMediaDataSource : FavoriteMediaRemoteDataSource {

    private fun collection(uid: String) =
        Firebase.firestore.collection(USERS_COLLECTION).document(uid).collection(FAVORITE_MEDIA_COLLECTION)

    private fun documentId(mediaId: Int, mediaType: String): String = "${mediaId}_$mediaType"

    override suspend fun save(uid: String, favorite: FavoriteMediaDto): Result<Unit> {
        return try {
            collection(uid)
                .document(documentId(favorite.mediaId, favorite.mediaType))
                .set(favorite.copy(syncedAt = Clock.System.now().toEpochMilliseconds()))
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to save favorite media to Firestore: ${e.message}"))
        }
    }

    override suspend fun delete(uid: String, mediaId: Int, mediaType: String): Result<Unit> {
        return try {
            collection(uid).document(documentId(mediaId, mediaType)).delete()
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to delete favorite media from Firestore: ${e.message}"))
        }
    }

    override suspend fun getAll(uid: String): Result<List<FavoriteMediaDto>> {
        return try {
            val snapshot = collection(uid).get()
            val favorites = snapshot.documents.mapNotNull { document ->
                try {
                    document.data<FavoriteMediaDto>()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
            Result.Success(favorites)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Failure(Exception("Failed to get favorite media from Firestore: ${e.message}"))
        }
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val FAVORITE_MEDIA_COLLECTION = "favoriteMedia"
    }
}
