package com.yumedev.seijakulistkmp.features.achievements.domain.models

data class UserMetrics(
    val userId: String,
    val episodesWatched: Int = 0,
    val chaptersRead: Int = 0,
    val volumesRead: Int = 0,
    val minutesWatched: Int = 0,
    val totalEntries: Int = 0,
    val animeCount: Int = 0,
    val mangaCount: Int = 0,
    val completedCount: Int = 0,
    val animeCompleted: Int = 0,
    val mangaCompleted: Int = 0,
    val ratingsGiven: Int = 0,
    val perfectScores: Int = 0,
    val favoriteEpisodesCount: Int = 0,
    val averageScore: Float = 0f,
    val uniqueScores: Set<Float> = emptySet(),
    val uniqueGenres: Set<String> = emptySet(),
    val uniqueStudios: Set<String> = emptySet(),
    val uniqueDecades: Set<Int> = emptySet(),
    val uniqueFormats: Set<String> = emptySet(),
    val usedStatuses: Set<String> = emptySet(),
    val completedLongSeries: Int = 0,
    val completedVeryLongSeries: Int = 0,
    val studioCompletions: Map<String, Int> = emptyMap(),
    val mediaIds: Set<Int> = emptySet()
)
