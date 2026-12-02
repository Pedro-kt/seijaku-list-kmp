package com.yumedev.seijakulistkmp.core.sync

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.android
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AndroidCloudPendingWritesMonitor : CloudPendingWritesMonitor {
    override suspend fun awaitPendingWrites() {
        suspendCancellableCoroutine { continuation ->
            Firebase.firestore.android.waitForPendingWrites()
                .addOnSuccessListener {
                    if (continuation.isActive) continuation.resume(Unit)
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
        }
    }
}
