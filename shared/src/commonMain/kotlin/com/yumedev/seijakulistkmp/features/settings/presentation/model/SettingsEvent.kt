package com.yumedev.seijakulistkmp.features.settings.presentation.model

import com.yumedev.seijakulistkmp.core.domain.model.MediaType

sealed interface SettingsEvent {
    data object LogoutCompleted : SettingsEvent
    data object LogoutFailed : SettingsEvent
    data object AccountDeleted : SettingsEvent
    data class DeleteAccountFailed(val reason: DeleteAccountFailure) : SettingsEvent
    data object ImportCompleted : SettingsEvent
    data class ImportFailed(val message: String) : SettingsEvent
    data class ExportReady(
        val xml: String,
        val fileName: String,
        val mediaType: MediaType,
        val unmatchedMalCount: Int
    ) : SettingsEvent
    data class ExportFailed(val message: String) : SettingsEvent
}
