package com.yumedev.seijakulistkmp.features.settings.presentation.model

sealed interface DeleteAccountUiState {
    data object Idle : DeleteAccountUiState
    data object Confirming : DeleteAccountUiState
    data object VerifyingIdentity : DeleteAccountUiState
    data class PasswordRequired(
        val isVerifying: Boolean = false,
        val error: DeleteAccountPasswordError? = null
    ) : DeleteAccountUiState
    data object InProgress : DeleteAccountUiState
}

enum class DeleteAccountPasswordError {
    WRONG_PASSWORD,
    TOO_MANY_REQUESTS
}

enum class DeleteAccountFailure {
    GENERIC,
    USER_MISMATCH
}
