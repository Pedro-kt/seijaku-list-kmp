package com.yumedev.seijakulistkmp.features.detail.domain.model

data class FavoriteMedia(
    val id: Int,
    val type: MediaType,
    val title: String?,
    val coverImageUrl: String?,
    val addedAt: Long
)
