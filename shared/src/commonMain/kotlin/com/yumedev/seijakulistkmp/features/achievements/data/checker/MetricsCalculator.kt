package com.yumedev.seijakulistkmp.features.achievements.data.checker

import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteEpisodeDao
import com.yumedev.seijakulistkmp.features.profile.data.local.dao.UserProfileDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class MetricsCalculator(
    private val userProfileDao: UserProfileDao,
    private val mediaListDao: MediaListDao,
    private val favoriteEpisodeDao: FavoriteEpisodeDao
) {

    suspend fun calculateMetrics(userId: String): UserMetrics = withContext(Dispatchers.Default) {
        val userProfile = userProfileDao.getCurrentProfileSync()

        val allEntries = mediaListDao.getAllEntries()

        val favoriteEpisodes = favoriteEpisodeDao.getAllByUser(userId)

        val animeEntries = allEntries.filter { it.mediaType == "ANIME" }
        val mangaEntries = allEntries.filter { it.mediaType == "MANGA" }

        val completedAnime = animeEntries.count {
            it.status == "COMPLETED" || it.finishDate != null
        }
        val completedManga = mangaEntries.count {
            it.status == "COMPLETED" || it.finishDate != null
        }

        val ratingsGiven = allEntries.count { it.score != null && it.score!! > 0 }
        val perfectScores = allEntries.count { it.score == 10f }

        val scores = allEntries.mapNotNull { it.score }.filter { it > 0 }
        val averageScore = if (scores.isNotEmpty()) {
            scores.average().toFloat()
        } else {
            0f
        }

        val uniqueScores = scores.toSet()

        val usedStatuses = allEntries.map { it.status }.toSet()

        val completedLongSeries = animeEntries.count {
            (it.status == "COMPLETED" || it.finishDate != null) &&
            (it.mediaTotalEpisodes ?: 0) >= 100
        }

        val completedVeryLongSeries = animeEntries.count {
            (it.status == "COMPLETED" || it.finishDate != null) &&
            (it.mediaTotalEpisodes ?: 0) >= 200
        }

        val uniqueFormats = allEntries
            .filter { it.mediaFormat != null }
            .map { it.mediaFormat!! }
            .toSet()

        val uniqueDecades = allEntries
            .filter { it.mediaStartYear != null }
            .map { (it.mediaStartYear!! / 10) * 10 }
            .toSet()

        val uniqueGenres = allEntries
            .mapNotNull { it.mediaGenres }
            .flatMap { parseGenresJson(it) }
            .toSet()

        val uniqueStudios = allEntries
            .mapNotNull { it.mediaStudios }
            .flatMap { parseGenresJson(it) }
            .toSet()

        val completedEntries = allEntries.filter {
            it.status == "COMPLETED" || it.finishDate != null
        }

        val studioCompletions = completedEntries
            .mapNotNull { it.mediaStudios }
            .flatMap { parseGenresJson(it) }
            .groupingBy { it }
            .eachCount()

        UserMetrics(
            userId = userId,
            episodesWatched = userProfile?.episodesWatched ?: 0,
            chaptersRead = userProfile?.chaptersRead ?: 0,
            volumesRead = userProfile?.volumesRead ?: 0,
            minutesWatched = userProfile?.minutesWatched ?: 0,
            totalEntries = allEntries.size,
            animeCount = animeEntries.size,
            mangaCount = mangaEntries.size,
            completedCount = completedAnime + completedManga,
            animeCompleted = completedAnime,
            mangaCompleted = completedManga,
            ratingsGiven = ratingsGiven,
            perfectScores = perfectScores,
            favoriteEpisodesCount = favoriteEpisodes.size,
            averageScore = averageScore,
            uniqueScores = uniqueScores,
            uniqueGenres = uniqueGenres,
            uniqueStudios = uniqueStudios,
            uniqueDecades = uniqueDecades,
            uniqueFormats = uniqueFormats,
            usedStatuses = usedStatuses,
            completedLongSeries = completedLongSeries,
            completedVeryLongSeries = completedVeryLongSeries,
            studioCompletions = studioCompletions
        )
    }

    private fun parseGenresJson(json: String): List<String> {
        return try {
            kotlinx.serialization.json.Json.decodeFromString<List<String>>(json)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
