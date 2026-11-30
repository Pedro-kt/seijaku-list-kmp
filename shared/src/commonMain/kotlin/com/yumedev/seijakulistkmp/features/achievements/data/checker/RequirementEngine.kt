package com.yumedev.seijakulistkmp.features.achievements.data.checker

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao

class RequirementEngine(
    private val mediaListDao: MediaListDao
) {

    suspend fun evaluate(requirement: AchievementRequirement, metrics: UserMetrics): Boolean {
        return when (requirement) {
            is AchievementRequirement.Counter -> evaluateCounter(requirement, metrics)
            is AchievementRequirement.Diversity -> evaluateDiversity(requirement, metrics)
            is AchievementRequirement.SpecialMedia -> evaluateSpecialMedia(requirement)
            is AchievementRequirement.MultiCondition -> evaluateMultiCondition(requirement, metrics)
        }
    }

    suspend fun getCurrentValue(requirement: AchievementRequirement, metrics: UserMetrics): Int {
        return when (requirement) {
            is AchievementRequirement.Counter -> getCounterValue(requirement.metric, metrics)
            is AchievementRequirement.Diversity -> getDiversityValue(requirement.metric, metrics)
            is AchievementRequirement.SpecialMedia -> if (evaluateSpecialMedia(requirement)) 1 else 0
            is AchievementRequirement.MultiCondition -> if (evaluateMultiCondition(requirement, metrics)) 1 else 0
        }
    }

    private fun evaluateCounter(counter: AchievementRequirement.Counter, metrics: UserMetrics): Boolean {
        val currentValue = getCounterValue(counter.metric, metrics)
        return currentValue >= counter.target
    }

    private fun getCounterValue(metric: AchievementRequirement.Metric, metrics: UserMetrics): Int {
        return when (metric) {
            AchievementRequirement.Metric.EPISODES_WATCHED -> metrics.episodesWatched
            AchievementRequirement.Metric.CHAPTERS_READ -> metrics.chaptersRead
            AchievementRequirement.Metric.VOLUMES_READ -> metrics.volumesRead
            AchievementRequirement.Metric.MINUTES_WATCHED -> metrics.minutesWatched
            AchievementRequirement.Metric.TOTAL_ENTRIES -> metrics.totalEntries
            AchievementRequirement.Metric.ANIME_COUNT -> metrics.animeCount
            AchievementRequirement.Metric.MANGA_COUNT -> metrics.mangaCount
            AchievementRequirement.Metric.COMPLETED_COUNT -> metrics.completedCount
            AchievementRequirement.Metric.ANIME_COMPLETED -> metrics.animeCompleted
            AchievementRequirement.Metric.MANGA_COMPLETED -> metrics.mangaCompleted
            AchievementRequirement.Metric.COMPLETED_MANGA_COUNT -> metrics.mangaCompleted
            AchievementRequirement.Metric.COMPLETED_LONG_SERIES -> metrics.completedLongSeries
            AchievementRequirement.Metric.COMPLETED_VERY_LONG_SERIES -> metrics.completedVeryLongSeries
            AchievementRequirement.Metric.FRANCHISE_COMPLETION -> metrics.franchiseCompletions.values.maxOrNull() ?: 0
            AchievementRequirement.Metric.RATINGS_GIVEN -> metrics.ratingsGiven
            AchievementRequirement.Metric.RATING_10_COUNT -> metrics.perfectScores
            AchievementRequirement.Metric.PERFECT_SCORES -> metrics.perfectScores
            AchievementRequirement.Metric.FAVORITE_EPISODES_COUNT -> metrics.favoriteEpisodesCount
            AchievementRequirement.Metric.AVERAGE_SCORE_RANGE -> {
                if (metrics.averageScore in 6f..8f && metrics.ratingsGiven >= 20) 1 else 0
            }
            AchievementRequirement.Metric.UNIQUE_SCORES_USED -> metrics.uniqueScores.size
            AchievementRequirement.Metric.ALL_STATUSES_USED -> metrics.usedStatuses.size
        }
    }

    private fun evaluateDiversity(diversity: AchievementRequirement.Diversity, metrics: UserMetrics): Boolean {
        val currentValue = getDiversityValue(diversity.metric, metrics)
        return currentValue >= diversity.target
    }

    private fun getDiversityValue(metric: AchievementRequirement.DiversityMetric, metrics: UserMetrics): Int {
        return when (metric) {
            AchievementRequirement.DiversityMetric.GENRES_WATCHED -> metrics.uniqueGenres.size
            AchievementRequirement.DiversityMetric.STUDIOS_WATCHED -> metrics.uniqueStudios.size
            AchievementRequirement.DiversityMetric.DECADES_WATCHED -> metrics.uniqueDecades.size
            AchievementRequirement.DiversityMetric.FORMATS_WATCHED -> metrics.uniqueFormats.size
        }
    }

    private suspend fun evaluateSpecialMedia(special: AchievementRequirement.SpecialMedia): Boolean {
        val allEntries = mediaListDao.getAllEntries()
        val matchingEntries = allEntries.filter { it.mediaId in special.mediaIds }

        return when (special.condition) {
            AchievementRequirement.MediaCondition.ANY -> matchingEntries.isNotEmpty()
            AchievementRequirement.MediaCondition.ALL -> matchingEntries.size == special.mediaIds.size
        }
    }

    private fun evaluateMultiCondition(multi: AchievementRequirement.MultiCondition, metrics: UserMetrics): Boolean {
        val results = multi.conditions.map { condition ->
            val currentValue = getCounterValue(condition.metric, metrics)
            currentValue >= condition.target
        }

        return when (multi.operator) {
            AchievementRequirement.Operator.AND -> results.all { it }
            AchievementRequirement.Operator.OR -> results.any { it }
        }
    }
}
