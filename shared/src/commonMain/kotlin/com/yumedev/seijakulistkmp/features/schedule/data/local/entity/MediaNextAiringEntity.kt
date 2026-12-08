package com.yumedev.seijakulistkmp.features.schedule.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "media_next_airing")
data class MediaNextAiringEntity(
    @PrimaryKey
    @ColumnInfo(name = "media_id")
    val mediaId: Int,
    @ColumnInfo(name = "next_episode")
    val nextEpisode: Int?,
    @ColumnInfo(name = "next_airing_at")
    val nextAiringAt: Long?,
    @ColumnInfo(name = "fetched_at")
    val fetchedAt: Long
)
