package com.yumedev.seijakulistkmp.features.achievements.data.checker

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserMetrics

class RequirementEngine {

    fun evaluate(requirement: AchievementRequirement, metrics: UserMetrics): Boolean {
        return when (requirement) {
            is AchievementRequirement.MultiCondition -> evaluateMultiCondition(requirement, metrics)
            else -> getCurrentValue(requirement, metrics) >= targetValue(requirement)
        }
    }

    fun getCurrentValue(requirement: AchievementRequirement, metrics: UserMetrics): Int {
        return when (requirement) {
            is AchievementRequirement.Counter -> getCounterValue(requirement.metric, metrics)
            is AchievementRequirement.Diversity -> getDiversityValue(requirement.metric, metrics)
            is AchievementRequirement.SpecialMedia -> requirement.mediaIds.count { it in metrics.mediaIds }
            is AchievementRequirement.MultiCondition -> if (evaluateMultiCondition(requirement, metrics)) 1 else 0
        }
    }

    fun targetValue(requirement: AchievementRequirement): Int {
        return when (requirement) {
            is AchievementRequirement.Counter -> requirement.target
            is AchievementRequirement.Diversity -> requirement.target
            is AchievementRequirement.SpecialMedia -> when (requirement.condition) {
                AchievementRequirement.MediaCondition.ANY -> 1
                AchievementRequirement.MediaCondition.ALL -> requirement.mediaIds.size
            }
            is AchievementRequirement.MultiCondition -> 1
        }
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
            AchievementRequirement.Metric.STUDIO_COMPLETION -> metrics.studioCompletions.values.maxOrNull() ?: 0
            AchievementRequirement.Metric.RATINGS_GIVEN -> metrics.ratingsGiven
            AchievementRequirement.Metric.RATING_10_COUNT -> metrics.perfectScores
            AchievementRequirement.Metric.PERFECT_SCORES -> metrics.perfectScores
            AchievementRequirement.Metric.FAVORITE_EPISODES_COUNT -> metrics.favoriteEpisodesCount
            AchievementRequirement.Metric.AVERAGE_SCORE_RANGE -> {
                if (metrics.averageScore in 6f..8f && metrics.ratingsGiven >= 20) 1 else 0
            }
            AchievementRequirement.Metric.UNIQUE_SCORES_USED -> metrics.uniqueScores.size
            AchievementRequirement.Metric.ALL_STATUSES_USED -> metrics.usedStatuses.count { it in VARIETY_STATUSES }
        }
    }

    private fun getDiversityValue(metric: AchievementRequirement.DiversityMetric, metrics: UserMetrics): Int {
        return when (metric) {
            AchievementRequirement.DiversityMetric.GENRES_WATCHED -> metrics.uniqueGenres.size
            AchievementRequirement.DiversityMetric.STUDIOS_WATCHED -> metrics.uniqueStudios.size
            AchievementRequirement.DiversityMetric.DECADES_WATCHED -> metrics.uniqueDecades.size
            AchievementRequirement.DiversityMetric.FORMATS_WATCHED -> metrics.uniqueFormats.size
        }
    }

    private fun evaluateMultiCondition(multi: AchievementRequirement.MultiCondition, metrics: UserMetrics): Boolean {
        val results = multi.conditions.map { condition ->
            getCounterValue(condition.metric, metrics) >= condition.target
        }
        return when (multi.operator) {
            AchievementRequirement.Operator.AND -> results.all { it }
            AchievementRequirement.Operator.OR -> results.any { it }
        }
    }

    companion object {
        val VARIETY_STATUSES = setOf("CURRENT", "COMPLETED", "PAUSED", "DROPPED", "PLANNING")
    }
}
