package com.yumedev.seijakulistkmp.core.cleanup

import android.app.NotificationManager
import android.content.Context
import coil3.SingletonImageLoader
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AndroidDeviceUserDataCleaner(
    private val context: Context
) : DeviceUserDataCleaner {

    override suspend fun clear() {
        clearImageCaches()
        clearUserFiles()
        clearNotifications()
        clearFirestoreCache()
    }

    private suspend fun clearImageCaches() = withContext(Dispatchers.IO) {
        val imageLoader = SingletonImageLoader.get(context)
        imageLoader.memoryCache?.clear()
        imageLoader.diskCache?.clear()
    }

    private suspend fun clearUserFiles() = withContext(Dispatchers.IO) {
        EXPORT_FILE_NAMES.forEach { name -> File(context.cacheDir, name).delete() }
        File(context.filesDir, LEGACY_PROFILE_IMAGES_DIR).deleteRecursively()
    }

    private fun clearNotifications() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.cancelAll()
    }

    private suspend fun clearFirestoreCache() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.terminate().awaitTask()
        firestore.clearPersistence().awaitTask()
    }

    private suspend fun Task<Void>.awaitTask() {
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener {
                if (continuation.isActive) continuation.resume(Unit)
            }
            addOnFailureListener { error ->
                if (continuation.isActive) continuation.resumeWithException(error)
            }
        }
    }

    private companion object {
        const val LEGACY_PROFILE_IMAGES_DIR = "profile_images"
        val EXPORT_FILE_NAMES = listOf("animelist.xml", "mangalist.xml")
    }
}
