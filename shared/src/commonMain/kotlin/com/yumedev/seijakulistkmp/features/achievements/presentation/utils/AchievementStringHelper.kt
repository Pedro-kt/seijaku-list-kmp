package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.*
import seijakulistkmp.shared.generated.resources.Res

@Composable
fun getAchievementString(key: String): String {
    val resource = getStringResource(key)
    return stringResource(resource)
}

fun getStringResource(key: String): StringResource {
    return when (key) {
        "category.explorer.name" -> Res.string.category_explorer_name
        "category.marathon.name" -> Res.string.category_marathon_name
        "category.completion.name" -> Res.string.category_completion_name
        "category.critic.name" -> Res.string.category_critic_name
        "category.special.name" -> Res.string.category_special_name

        "achievement.explorer_first.name" -> Res.string.achievement_explorer_first_name
        "achievement.explorer_first.description" -> Res.string.achievement_explorer_first_description
        "achievement.explorer_casual.name" -> Res.string.achievement_explorer_casual_name
        "achievement.explorer_casual.description" -> Res.string.achievement_explorer_casual_description
        "achievement.explorer_dedicated.name" -> Res.string.achievement_explorer_dedicated_name
        "achievement.explorer_dedicated.description" -> Res.string.achievement_explorer_dedicated_description
        "achievement.explorer_expert.name" -> Res.string.achievement_explorer_expert_name
        "achievement.explorer_expert.description" -> Res.string.achievement_explorer_expert_description
        "achievement.explorer_library.name" -> Res.string.achievement_explorer_library_name
        "achievement.explorer_library.description" -> Res.string.achievement_explorer_library_description
        "achievement.explorer_genres_starter.name" -> Res.string.achievement_explorer_genres_starter_name
        "achievement.explorer_genres_starter.description" -> Res.string.achievement_explorer_genres_starter_description
        "achievement.explorer_genres.name" -> Res.string.achievement_explorer_genres_name
        "achievement.explorer_genres.description" -> Res.string.achievement_explorer_genres_description
        "achievement.explorer_studios.name" -> Res.string.achievement_explorer_studios_name
        "achievement.explorer_studios.description" -> Res.string.achievement_explorer_studios_description
        "achievement.explorer_decades.name" -> Res.string.achievement_explorer_decades_name
        "achievement.explorer_decades.description" -> Res.string.achievement_explorer_decades_description
        "achievement.explorer_formats.name" -> Res.string.achievement_explorer_formats_name
        "achievement.explorer_formats.description" -> Res.string.achievement_explorer_formats_description

        "achievement.marathon_first_ep.name" -> Res.string.achievement_marathon_first_ep_name
        "achievement.marathon_first_ep.description" -> Res.string.achievement_marathon_first_ep_description
        "achievement.marathon_starter.name" -> Res.string.achievement_marathon_starter_name
        "achievement.marathon_starter.description" -> Res.string.achievement_marathon_starter_description
        "achievement.marathon_enthusiast.name" -> Res.string.achievement_marathon_enthusiast_name
        "achievement.marathon_enthusiast.description" -> Res.string.achievement_marathon_enthusiast_description
        "achievement.marathon_dedicated.name" -> Res.string.achievement_marathon_dedicated_name
        "achievement.marathon_dedicated.description" -> Res.string.achievement_marathon_dedicated_description
        "achievement.marathon_veteran.name" -> Res.string.achievement_marathon_veteran_name
        "achievement.marathon_veteran.description" -> Res.string.achievement_marathon_veteran_description
        "achievement.marathon_legend.name" -> Res.string.achievement_marathon_legend_name
        "achievement.marathon_legend.description" -> Res.string.achievement_marathon_legend_description
        "achievement.marathon_manga_starter.name" -> Res.string.achievement_marathon_manga_starter_name
        "achievement.marathon_manga_starter.description" -> Res.string.achievement_marathon_manga_starter_description
        "achievement.marathon_manga_volumes.name" -> Res.string.achievement_marathon_manga_volumes_name
        "achievement.marathon_manga_volumes.description" -> Res.string.achievement_marathon_manga_volumes_description
        "achievement.marathon_manga_dedicated.name" -> Res.string.achievement_marathon_manga_dedicated_name
        "achievement.marathon_manga_dedicated.description" -> Res.string.achievement_marathon_manga_dedicated_description
        "achievement.marathon_minutes_1k.name" -> Res.string.achievement_marathon_minutes_1k_name
        "achievement.marathon_minutes_1k.description" -> Res.string.achievement_marathon_minutes_1k_description

        "achievement.completion_first.name" -> Res.string.achievement_completion_first_name
        "achievement.completion_first.description" -> Res.string.achievement_completion_first_description
        "achievement.completion_finisher.name" -> Res.string.achievement_completion_finisher_name
        "achievement.completion_finisher.description" -> Res.string.achievement_completion_finisher_description
        "achievement.completion_disciplined.name" -> Res.string.achievement_completion_disciplined_name
        "achievement.completion_disciplined.description" -> Res.string.achievement_completion_disciplined_description
        "achievement.completion_unstoppable.name" -> Res.string.achievement_completion_unstoppable_name
        "achievement.completion_unstoppable.description" -> Res.string.achievement_completion_unstoppable_description
        "achievement.completion_master.name" -> Res.string.achievement_completion_master_name
        "achievement.completion_master.description" -> Res.string.achievement_completion_master_description
        "achievement.completion_long.name" -> Res.string.achievement_completion_long_name
        "achievement.completion_long.description" -> Res.string.achievement_completion_long_description
        "achievement.completion_very_long.name" -> Res.string.achievement_completion_very_long_name
        "achievement.completion_very_long.description" -> Res.string.achievement_completion_very_long_description
        "achievement.completion_studio_marathoner.name" -> Res.string.achievement_completion_studio_marathoner_name
        "achievement.completion_studio_marathoner.description" -> Res.string.achievement_completion_studio_marathoner_description
        "achievement.completion_manga_first.name" -> Res.string.achievement_completion_manga_first_name
        "achievement.completion_manga_first.description" -> Res.string.achievement_completion_manga_first_description
        "achievement.completion_manga_10.name" -> Res.string.achievement_completion_manga_10_name
        "achievement.completion_manga_10.description" -> Res.string.achievement_completion_manga_10_description

        "achievement.critic_first.name" -> Res.string.achievement_critic_first_name
        "achievement.critic_first.description" -> Res.string.achievement_critic_first_description
        "achievement.critic_casual.name" -> Res.string.achievement_critic_casual_name
        "achievement.critic_casual.description" -> Res.string.achievement_critic_casual_description
        "achievement.critic_experienced.name" -> Res.string.achievement_critic_experienced_name
        "achievement.critic_experienced.description" -> Res.string.achievement_critic_experienced_description
        "achievement.critic_professional.name" -> Res.string.achievement_critic_professional_name
        "achievement.critic_professional.description" -> Res.string.achievement_critic_professional_description
        "achievement.critic_masterpiece.name" -> Res.string.achievement_critic_masterpiece_name
        "achievement.critic_masterpiece.description" -> Res.string.achievement_critic_masterpiece_description
        "achievement.critic_demanding.name" -> Res.string.achievement_critic_demanding_name
        "achievement.critic_demanding.description" -> Res.string.achievement_critic_demanding_description
        "achievement.critic_average.name" -> Res.string.achievement_critic_average_name
        "achievement.critic_average.description" -> Res.string.achievement_critic_average_description
        "achievement.critic_favorites.name" -> Res.string.achievement_critic_favorites_name
        "achievement.critic_favorites.description" -> Res.string.achievement_critic_favorites_description
        "achievement.critic_favorites_dedicated.name" -> Res.string.achievement_critic_favorites_dedicated_name
        "achievement.critic_favorites_dedicated.description" -> Res.string.achievement_critic_favorites_dedicated_description
        "achievement.critic_variety.name" -> Res.string.achievement_critic_variety_name
        "achievement.critic_variety.description" -> Res.string.achievement_critic_variety_description

        "achievement.special_after_school.name" -> Res.string.achievement_special_after_school_name
        "achievement.special_after_school.description" -> Res.string.achievement_special_after_school_description

        else -> Res.string.achievements_error_unknown
    }
}
