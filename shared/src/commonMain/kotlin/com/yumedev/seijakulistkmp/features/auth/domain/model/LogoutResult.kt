package com.yumedev.seijakulistkmp.features.auth.domain.model

sealed interface LogoutResult {
    data object Success : LogoutResult
    data class PendingChanges(val count: Int) : LogoutResult
}
