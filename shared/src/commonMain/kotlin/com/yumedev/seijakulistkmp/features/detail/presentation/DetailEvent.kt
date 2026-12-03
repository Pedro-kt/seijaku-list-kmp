package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.features.tracking.presentation.components.ProgressUndoInfo

sealed class DetailEvent {
    data class ShowError(val message: String) : DetailEvent()
    data class ShowSuccess(val message: String) : DetailEvent()
    data object NavigateBack : DetailEvent()
    data class ShowUndo(val info: ProgressUndoInfo) : DetailEvent()
}
