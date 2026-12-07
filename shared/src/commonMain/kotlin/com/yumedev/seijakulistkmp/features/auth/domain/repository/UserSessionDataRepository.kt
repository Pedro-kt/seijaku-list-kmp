package com.yumedev.seijakulistkmp.features.auth.domain.repository

interface UserSessionDataRepository {
    suspend fun uploadPendingChanges(): Int

    suspend fun clearLocalUserData()

    suspend fun <T> withSyncPaused(block: suspend () -> T): T

    fun isWipePending(): Boolean

    fun setWipePending(pending: Boolean)
}
