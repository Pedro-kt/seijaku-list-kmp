package com.yumedev.seijakulistkmp.features.detail.domain.model

sealed interface DetailLoad {
    data class Cached(val detail: MediaDetail) : DetailLoad
    data class Fresh(val detail: MediaDetail) : DetailLoad
    data class Failed(val error: Throwable, val hasData: Boolean) : DetailLoad
}
