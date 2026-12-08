package com.yumedev.seijakulistkmp.features.achievements.data.checker

import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteEpisodeDao
import com.yumedev.seijakulistkmp.features.profile.data.statistics.ListStatistics
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class MetricsCalculator(
    private val mediaListDao: MediaListDao,
    private val favoriteEpisodeDao: FavoriteEpisodeDao
) {

    suspend fun calculateMetrics(userId: String): UserMetrics = withContext(Dispatchers.Default) {
        val entries = mediaListDao.getAllEntries()
        val favoriteEpisodesCount = favoriteEpisodeDao.getAllByUser(userId).size
        compute(userId, entries, favoriteEpisodesCount)
    }

    companion object {
        const val LONG_SERIES_EPISODES = 50
        const val VERY_LONG_SERIES_EPISODES = 100

        private const val STATUS_COMPLETED = "COMPLETED"

        private val RAW_FORMATS = setOf(
            "TV", "TV_SHORT", "MOVIE", "SPECIAL", "OVA", "ONA", "MUSIC", "MANGA", "NOVEL", "ONE_SHOT"
        )

        private val json = Json { ignoreUnknownKeys = true }

        fun compute(
            userId: String,
            entries: List<MediaListEntryEntity>,
            favoriteEpisodesCount: Int
        ): UserMetrics {
            val stats = ListStatistics.from(entries)
            val animeEntries = entries.filter { it.mediaType == "ANIME" }
            val mangaEntries = entries.filter { it.mediaType == "MANGA" }
            val completedEntries = entries.filter { it.status == STATUS_COMPLETED }
            val completedAnime = animeEntries.filter { it.status == STATUS_COMPLETED }
            val completedManga = mangaEntries.count { it.status == STATUS_COMPLETED }

            val scores = entries.mapNotNull { it.score }.filter { it > 0f }
            val parsedStudios = entries.associate { it.id to parseList(it.mediaStudios) }

            return UserMetrics(
                userId = userId,
                episodesWatched = stats.episodesWatched,
                chaptersRead = stats.chaptersRead,
                volumesRead = stats.volumesRead,
                minutesWatched = stats.minutesWatched,
                totalEntries = entries.size,
                animeCount = animeEntries.size,
                mangaCount = mangaEntries.size,
                completedCount = completedAnime.size + completedManga,
                animeCompleted = completedAnime.size,
                mangaCompleted = completedManga,
                ratingsGiven = scores.size,
                perfectScores = scores.count { it == 10f },
                favoriteEpisodesCount = favoriteEpisodesCount,
                averageScore = if (scores.isNotEmpty()) scores.average().toFloat() else 0f,
                uniqueScores = scores.toSet(),
                uniqueGenres = entries.flatMap { parseList(it.mediaGenres) }.toSet(),
                uniqueStudios = parsedStudios.values.flatten().toSet(),
                uniqueDecades = entries.mapNotNull { it.mediaStartYear }.map { (it / 10) * 10 }.toSet(),
                uniqueFormats = entries.mapNotNull { it.mediaFormat }.filter { it in RAW_FORMATS }.toSet(),
                usedStatuses = entries.map { it.status }.toSet(),
                completedLongSeries = completedAnime.count { (it.mediaTotalEpisodes ?: 0) >= LONG_SERIES_EPISODES },
                completedVeryLongSeries = completedAnime.count { (it.mediaTotalEpisodes ?: 0) >= VERY_LONG_SERIES_EPISODES },
                studioCompletions = completedEntries
                    .flatMap { parsedStudios[it.id].orEmpty().distinct() }
                    .groupingBy { it }
                    .eachCount(),
                mediaIds = entries.map { it.mediaId }.toSet()
            )
        }

        private fun parseList(value: String?): List<String> {
            if (value.isNullOrBlank()) return emptyList()
            return try {
                json.decodeFromString<List<String>>(value)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
