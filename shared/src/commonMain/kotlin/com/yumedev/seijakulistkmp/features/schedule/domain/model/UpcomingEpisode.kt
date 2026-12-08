package com.yumedev.seijakulistkmp.features.schedule.domain.model

data class UpcomingEpisode(
    val mediaId: Int,
    val mediaTitle: String,
    val episode: Int,
    val airingAt: Long
)
