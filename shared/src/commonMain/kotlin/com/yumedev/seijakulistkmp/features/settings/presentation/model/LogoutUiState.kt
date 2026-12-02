package com.yumedev.seijakulistkmp.features.settings.presentation.model

sealed interface LogoutUiState {
    data object Idle : LogoutUiState
    data object Confirming : LogoutUiState
    data object InProgress : LogoutUiState
    data class PendingChanges(val count: Int) : LogoutUiState
}
