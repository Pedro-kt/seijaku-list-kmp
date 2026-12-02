package com.yumedev.seijakulistkmp.features.auth.domain.repository

interface UserSessionDataRepository {
    suspend fun uploadPendingChanges(): Int

    suspend fun clearLocalUserData()

    fun isWipePending(): Boolean

    fun setWipePending(pending: Boolean)
}
