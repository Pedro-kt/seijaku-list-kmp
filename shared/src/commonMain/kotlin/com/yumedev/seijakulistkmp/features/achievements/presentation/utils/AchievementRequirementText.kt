package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.DiversityMetric
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementRequirement.Metric
import org.jetbrains.compose.resources.StringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_rule_all_statuses_used
import seijakulistkmp.shared.generated.resources.achievements_rule_chapters_read
import seijakulistkmp.shared.generated.resources.achievements_rule_completed_count
import seijakulistkmp.shared.generated.resources.achievements_rule_completed_long_series
import seijakulistkmp.shared.generated.resources.achievements_rule_completed_manga_count
import seijakulistkmp.shared.generated.resources.achievements_rule_completed_very_long_series
import seijakulistkmp.shared.generated.resources.achievements_rule_decades_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_episodes_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_favorite_episodes_count
import seijakulistkmp.shared.generated.resources.achievements_rule_formats_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_genres_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_minutes_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_perfect_scores
import seijakulistkmp.shared.generated.resources.achievements_rule_ratings_given
import seijakulistkmp.shared.generated.resources.achievements_rule_studio_completion
import seijakulistkmp.shared.generated.resources.achievements_rule_studios_watched
import seijakulistkmp.shared.generated.resources.achievements_rule_total_entries
import seijakulistkmp.shared.generated.resources.achievements_rule_unique_scores_used
import seijakulistkmp.shared.generated.resources.achievements_rule_volumes_read

fun requirementRule(requirement: AchievementRequirement): StringResource? = when (requirement) {
    is AchievementRequirement.Counter -> metricRule(requirement.metric)
    is AchievementRequirement.Diversity -> diversityRule(requirement.metric)
    is AchievementRequirement.MultiCondition -> null
    is AchievementRequirement.SpecialMedia -> null
}

private fun metricRule(metric: Metric): StringResource? = when (metric) {
    Metric.TOTAL_ENTRIES -> Res.string.achievements_rule_total_entries
    Metric.EPISODES_WATCHED -> Res.string.achievements_rule_episodes_watched
    Metric.CHAPTERS_READ -> Res.string.achievements_rule_chapters_read
    Metric.VOLUMES_READ -> Res.string.achievements_rule_volumes_read
    Metric.MINUTES_WATCHED -> Res.string.achievements_rule_minutes_watched
    Metric.COMPLETED_COUNT -> Res.string.achievements_rule_completed_count
    Metric.COMPLETED_MANGA_COUNT,
    Metric.MANGA_COMPLETED -> Res.string.achievements_rule_completed_manga_count
    Metric.COMPLETED_LONG_SERIES -> Res.string.achievements_rule_completed_long_series
    Metric.COMPLETED_VERY_LONG_SERIES -> Res.string.achievements_rule_completed_very_long_series
    Metric.STUDIO_COMPLETION -> Res.string.achievements_rule_studio_completion
    Metric.RATINGS_GIVEN -> Res.string.achievements_rule_ratings_given
    Metric.PERFECT_SCORES,
    Metric.RATING_10_COUNT -> Res.string.achievements_rule_perfect_scores
    Metric.UNIQUE_SCORES_USED -> Res.string.achievements_rule_unique_scores_used
    Metric.FAVORITE_EPISODES_COUNT -> Res.string.achievements_rule_favorite_episodes_count
    Metric.ALL_STATUSES_USED -> Res.string.achievements_rule_all_statuses_used
    Metric.ANIME_COUNT,
    Metric.MANGA_COUNT,
    Metric.ANIME_COMPLETED,
    Metric.AVERAGE_SCORE_RANGE -> null
}

private fun diversityRule(metric: DiversityMetric): StringResource = when (metric) {
    DiversityMetric.GENRES_WATCHED -> Res.string.achievements_rule_genres_watched
    DiversityMetric.STUDIOS_WATCHED -> Res.string.achievements_rule_studios_watched
    DiversityMetric.DECADES_WATCHED -> Res.string.achievements_rule_decades_watched
    DiversityMetric.FORMATS_WATCHED -> Res.string.achievements_rule_formats_watched
}
