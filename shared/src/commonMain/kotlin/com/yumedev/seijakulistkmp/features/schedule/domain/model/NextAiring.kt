package com.yumedev.seijakulistkmp.features.schedule.domain.model

data class NextAiring(
    val mediaId: Int,
    val episode: Int,
    val airingAt: Long
)
