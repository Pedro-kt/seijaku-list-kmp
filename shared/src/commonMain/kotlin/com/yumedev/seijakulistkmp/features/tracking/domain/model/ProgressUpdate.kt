package com.yumedev.seijakulistkmp.features.tracking.domain.model

data class ProgressUpdate(
    val progress: Int,
    val status: MediaListStatus?
)
