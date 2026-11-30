package com.yumedev.seijakulistkmp.features.achievements.domain.models

sealed class AchievementRequirement {
    data class Counter(
        val metric: Metric,
        val target: Int
    ) : AchievementRequirement()

    data class MultiCondition(
        val conditions: List<Condition>,
        val operator: Operator
    ) : AchievementRequirement()

    data class Diversity(
        val metric: DiversityMetric,
        val target: Int
    ) : AchievementRequirement()

    data class SpecialMedia(
        val mediaIds: List<Int>,
        val condition: MediaCondition
    ) : AchievementRequirement()

    enum class Metric {
        EPISODES_WATCHED,
        CHAPTERS_READ,
        VOLUMES_READ,
        MINUTES_WATCHED,
        TOTAL_ENTRIES,
        ANIME_COUNT,
        MANGA_COUNT,
        COMPLETED_COUNT,
        ANIME_COMPLETED,
        MANGA_COMPLETED,
        COMPLETED_MANGA_COUNT,
        COMPLETED_LONG_SERIES,
        COMPLETED_VERY_LONG_SERIES,
        FRANCHISE_COMPLETION,
        RATINGS_GIVEN,
        RATING_10_COUNT,
        PERFECT_SCORES,
        FAVORITE_EPISODES_COUNT,
        AVERAGE_SCORE_RANGE,
        UNIQUE_SCORES_USED,
        ALL_STATUSES_USED
    }

    enum class DiversityMetric {
        GENRES_WATCHED,
        STUDIOS_WATCHED,
        DECADES_WATCHED,
        FORMATS_WATCHED
    }

    enum class Operator {
        AND,
        OR
    }

    enum class MediaCondition {
        ANY,
        ALL
    }

    data class Condition(
        val metric: Metric,
        val target: Int
    )
}
