package com.yumedev.seijakulistkmp.features.achievements.domain.models

data class AchievementCategory(
    val id: String,
    val name: String,
    val iconName: String,
    val color: String,
    val order: Int
)
