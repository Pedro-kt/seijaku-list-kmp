package com.yumedev.seijakulistkmp.features.achievements.data.local.entities

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "achievements",
    indices = [
        Index(value = ["category_id"]),
        Index(value = ["tier"])
    ]
)
data class AchievementEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "category_id")
    val categoryId: String,

    @ColumnInfo(name = "name_key")
    val nameKey: String,

    @ColumnInfo(name = "description_key")
    val descriptionKey: String,

    @ColumnInfo(name = "icon_name")
    val iconName: String,

    @ColumnInfo(name = "shape_name")
    val shapeName: String,

    val tier: String,

    val points: Int,

    @ColumnInfo(name = "is_secret")
    val isSecret: Boolean,

    @ColumnInfo(name = "is_temporal")
    val isTemporal: Boolean,

    @ColumnInfo(name = "temporal_start_date")
    val temporalStartDate: String?,

    @ColumnInfo(name = "temporal_end_date")
    val temporalEndDate: String?,

    @ColumnInfo(name = "requirement_json")
    val requirementJson: String,

    val order: Int
)
