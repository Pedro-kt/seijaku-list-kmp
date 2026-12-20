package com.yumedev.seijakulistkmp.features.detail.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class FavoriteMediaDto(
    val mediaId: Int = 0,
    val mediaType: String = "",
    val title: String? = null,
    val coverImageUrl: String? = null,
    val addedAt: Long = 0,
    val syncedAt: Long? = null
)
