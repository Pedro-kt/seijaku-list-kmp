package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.data.remote.dto.FavoriteMediaDto
import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteMedia
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType

fun FavoriteMediaEntity.toDomain(): FavoriteMedia? {
    val type = MediaType.entries.firstOrNull { it.name == mediaType } ?: return null
    return FavoriteMedia(
        id = mediaId,
        type = type,
        title = title,
        coverImageUrl = coverImageUrl,
        addedAt = addedAt
    )
}

fun FavoriteMediaEntity.toDto(): FavoriteMediaDto = FavoriteMediaDto(
    mediaId = mediaId,
    mediaType = mediaType,
    title = title,
    coverImageUrl = coverImageUrl,
    addedAt = addedAt,
    syncedAt = syncedAt
)

fun FavoriteMediaDto.toEntity(syncedAt: Long): FavoriteMediaEntity = FavoriteMediaEntity(
    mediaId = mediaId,
    mediaType = mediaType,
    addedAt = addedAt,
    title = title,
    coverImageUrl = coverImageUrl,
    syncedAt = syncedAt
)
