package com.yumedev.seijakulistkmp.features.detail.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity

@Entity(
    tableName = "favorite_media",
    primaryKeys = ["media_id", "media_type"]
)
data class FavoriteMediaEntity(
    @ColumnInfo(name = "media_id")
    val mediaId: Int,

    @ColumnInfo(name = "media_type")
    val mediaType: String,

    @ColumnInfo(name = "added_at")
    val addedAt: Long,

    @ColumnInfo(name = "title")
    val title: String? = null,

    @ColumnInfo(name = "cover_image_url")
    val coverImageUrl: String? = null,

    @ColumnInfo(name = "synced_at")
    val syncedAt: Long? = null
)
