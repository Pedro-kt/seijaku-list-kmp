package com.yumedev.seijakulistkmp.features.achievements.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "achievement_categories",
    indices = [Index(value = ["id"], unique = true)]
)
data class AchievementCategoryEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "name_key")
    val nameKey: String,

    @ColumnInfo(name = "icon_name")
    val iconName: String,

    val color: String,

    val order: Int
)
