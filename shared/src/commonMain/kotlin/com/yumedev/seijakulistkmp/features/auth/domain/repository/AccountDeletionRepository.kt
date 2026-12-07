package com.yumedev.seijakulistkmp.features.auth.domain.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result

interface AccountDeletionRepository {
    suspend fun deleteRemoteUserData(uid: String): Result<Unit>

    suspend fun clearDeviceResidualData()

    fun isResidualWipePending(): Boolean

    fun setResidualWipePending(pending: Boolean)
}
