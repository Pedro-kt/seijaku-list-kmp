package com.yumedev.seijakulistkmp.features.settings.presentation.model

sealed interface SettingsEvent {
    data object LogoutCompleted : SettingsEvent
    data object LogoutFailed : SettingsEvent
}
