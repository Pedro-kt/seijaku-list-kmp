package com.yumedev.seijakulistkmp.features.profile.data.statistics

import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity

data class ListStatistics(
    val animeCount: Int,
    val animeMeanScore: Double,
    val episodesWatched: Int,
    val minutesWatched: Int,
    val mangaCount: Int,
    val mangaMeanScore: Double,
    val chaptersRead: Int,
    val volumesRead: Int
) {
    companion object {
        private const val MINUTES_PER_EPISODE = 24

        fun from(entries: List<MediaListEntryEntity>): ListStatistics {
            val animeEntries = entries.filter { it.mediaType == "ANIME" }
            val mangaEntries = entries.filter { it.mediaType == "MANGA" }
            val episodesWatched = animeEntries.sumOf { it.progress }

            return ListStatistics(
                animeCount = animeEntries.size,
                animeMeanScore = meanScore(animeEntries),
                episodesWatched = episodesWatched,
                minutesWatched = episodesWatched * MINUTES_PER_EPISODE,
                mangaCount = mangaEntries.size,
                mangaMeanScore = meanScore(mangaEntries),
                chaptersRead = mangaEntries.sumOf { it.progress },
                volumesRead = mangaEntries.sumOf { volumesRead(it) }
            )
        }

        private fun meanScore(entries: List<MediaListEntryEntity>): Double {
            val scores = entries.mapNotNull { it.score?.toDouble() }
            return if (scores.isNotEmpty()) scores.average() else 0.0
        }

        private fun volumesRead(entry: MediaListEntryEntity): Int {
            val explicit = entry.progressVolumes
            if (explicit != null && explicit > 0) return explicit

            val totalChapters = entry.mediaTotalChapters ?: 0
            val totalVolumes = entry.mediaTotalVolumes ?: 0
            return if (totalChapters > 0 && totalVolumes > 0 && entry.progress > 0) {
                ((entry.progress.toFloat() / totalChapters) * totalVolumes).toInt()
            } else {
                0
            }
        }
    }
}
