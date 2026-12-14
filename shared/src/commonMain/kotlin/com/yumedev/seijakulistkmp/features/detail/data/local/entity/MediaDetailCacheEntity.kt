package com.yumedev.seijakulistkmp.features.detail.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index

@Entity(
    tableName = "media_detail_cache",
    primaryKeys = ["media_id", "media_type"],
    indices = [Index(value = ["fetched_at"])]
)
data class MediaDetailCacheEntity(
    @ColumnInfo(name = "media_id")
    val mediaId: Int,

    @ColumnInfo(name = "media_type")
    val mediaType: String,

    @ColumnInfo(name = "json")
    val json: String,

    @ColumnInfo(name = "fetched_at")
    val fetchedAt: Long
)
