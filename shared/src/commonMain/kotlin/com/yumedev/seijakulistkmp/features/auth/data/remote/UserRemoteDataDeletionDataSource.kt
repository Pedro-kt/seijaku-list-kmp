package com.yumedev.seijakulistkmp.features.auth.data.remote

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentReference
import dev.gitlive.firebase.firestore.Source
import dev.gitlive.firebase.firestore.firestore
import dev.gitlive.firebase.storage.StorageReference
import dev.gitlive.firebase.storage.storage

class UserRemoteDataDeletionDataSource {

    suspend fun deleteAllUserData(uid: String) {
        deleteFirestoreData(uid)
        deleteStorageFiles(uid)
    }

    private suspend fun deleteFirestoreData(uid: String) {
        val userDocument = Firebase.firestore.collection(USERS_COLLECTION).document(uid)
        USER_SUBCOLLECTIONS.forEach { subcollection ->
            deleteCollection(userDocument, subcollection)
        }
        userDocument.delete()
    }

    private suspend fun deleteCollection(userDocument: DocumentReference, name: String) {
        val collection = userDocument.collection(name)
        while (true) {
            val snapshot = collection.limit(PAGE_SIZE).get(Source.SERVER)
            val documents = snapshot.documents
            if (documents.isEmpty()) return

            val batch = Firebase.firestore.batch()
            documents.forEach { document -> batch.delete(document.reference) }
            batch.commit()

            if (documents.size < PAGE_SIZE) return
        }
    }

    private suspend fun deleteStorageFiles(uid: String) {
        val userFolder = Firebase.storage.reference.child(PROFILE_IMAGES_FOLDER).child(uid)
        deleteFolderRecursively(userFolder)
    }

    private suspend fun deleteFolderRecursively(folder: StorageReference) {
        val listResult = folder.listAll()
        listResult.items.forEach { item -> item.delete() }
        listResult.prefixes.forEach { prefix -> deleteFolderRecursively(prefix) }
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val PROFILE_IMAGES_FOLDER = "userProfiles"
        const val PAGE_SIZE = 200
        val USER_SUBCOLLECTIONS = listOf(
            "mediaList",
            "favoriteEpisodes",
            "favoriteMedia",
            "achievements",
            "user_level",
            "animes"
        )
    }
}
