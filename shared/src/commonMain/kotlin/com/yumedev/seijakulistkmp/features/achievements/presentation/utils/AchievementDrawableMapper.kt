package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import org.jetbrains.compose.resources.DrawableResource
import seijakulistkmp.shared.generated.resources.*

object AchievementDrawableMapper {
    fun getDrawable(achievementId: String, isUnlocked: Boolean): DrawableResource {
        return when (achievementId) {
            "explorer_first" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_first else Res.drawable.ic_achievement_explorer_first_locked
            "explorer_casual" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_casual else Res.drawable.ic_achievement_explorer_casual_locked
            "explorer_dedicated" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_dedicated else Res.drawable.ic_achievement_explorer_dedicated_locked
            "explorer_expert" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_expert else Res.drawable.ic_achievement_explorer_expert_locked
            "explorer_library" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_library else Res.drawable.ic_achievement_explorer_library_locked
            "explorer_genres_starter" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_genres_starter else Res.drawable.ic_achievement_explorer_genres_starter_locked
            "explorer_genres" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_genres else Res.drawable.ic_achievement_explorer_genres_locked
            "explorer_studios" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_studios else Res.drawable.ic_achievement_explorer_studios_locked
            "explorer_decades" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_decades else Res.drawable.ic_achievement_explorer_decades_locked
            "explorer_formats" -> if (isUnlocked) Res.drawable.ic_achievement_explorer_formats else Res.drawable.ic_achievement_explorer_formats_locked

            "marathon_first_ep" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_first_ep else Res.drawable.ic_achievement_marathon_first_ep_locked
            "marathon_starter" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_starter else Res.drawable.ic_achievement_marathon_starter_locked
            "marathon_enthusiast" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_enthusiast else Res.drawable.ic_achievement_marathon_enthusiast_locked
            "marathon_dedicated" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_dedicated else Res.drawable.ic_achievement_marathon_dedicated_locked
            "marathon_veteran" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_veteran else Res.drawable.ic_achievement_marathon_veteran_locked
            "marathon_legend" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_legend else Res.drawable.ic_achievement_marathon_legend_locked
            "marathon_manga_starter" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_manga_starter else Res.drawable.ic_achievement_marathon_manga_starter_locked
            "marathon_manga_volumes" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_manga_volumes else Res.drawable.ic_achievement_marathon_manga_volumes_locked
            "marathon_manga_dedicated" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_manga_dedicated else Res.drawable.ic_achievement_marathon_manga_dedicated_locked
            "marathon_minutes_1k" -> if (isUnlocked) Res.drawable.ic_achievement_marathon_minutes_1k else Res.drawable.ic_achievement_marathon_minutes_1k_locked

            "completion_first" -> if (isUnlocked) Res.drawable.ic_achievement_completion_first else Res.drawable.ic_achievement_completion_first_locked
            "completion_finisher" -> if (isUnlocked) Res.drawable.ic_achievement_completion_finisher else Res.drawable.ic_achievement_completion_finisher_locked
            "completion_disciplined" -> if (isUnlocked) Res.drawable.ic_achievement_completion_disciplined else Res.drawable.ic_achievement_completion_disciplined_locked
            "completion_unstoppable" -> if (isUnlocked) Res.drawable.ic_achievement_completion_unstoppable else Res.drawable.ic_achievement_completion_unstoppable_locked
            "completion_master" -> if (isUnlocked) Res.drawable.ic_achievement_completion_master else Res.drawable.ic_achievement_completion_master_locked
            "completion_long" -> if (isUnlocked) Res.drawable.ic_achievement_completion_long else Res.drawable.ic_achievement_completion_long_locked
            "completion_very_long" -> if (isUnlocked) Res.drawable.ic_achievement_completion_very_long else Res.drawable.ic_achievement_completion_very_long_locked
            "completion_studio_marathoner" -> if (isUnlocked) Res.drawable.ic_achievement_completion_studio_marathoner else Res.drawable.ic_achievement_completion_studio_marathoner_locked
            "completion_manga_first" -> if (isUnlocked) Res.drawable.ic_achievement_completion_manga_first else Res.drawable.ic_achievement_completion_manga_first_locked
            "completion_manga_10" -> if (isUnlocked) Res.drawable.ic_achievement_completion_manga_10 else Res.drawable.ic_achievement_completion_manga_10_locked

            "critic_first" -> if (isUnlocked) Res.drawable.ic_achievement_critic_first else Res.drawable.ic_achievement_critic_first_locked
            "critic_casual" -> if (isUnlocked) Res.drawable.ic_achievement_critic_casual else Res.drawable.ic_achievement_critic_casual_locked
            "critic_experienced" -> if (isUnlocked) Res.drawable.ic_achievement_critic_experienced else Res.drawable.ic_achievement_critic_experienced_locked
            "critic_professional" -> if (isUnlocked) Res.drawable.ic_achievement_critic_professional else Res.drawable.ic_achievement_critic_professional_locked
            "critic_masterpiece" -> if (isUnlocked) Res.drawable.ic_achievement_critic_masterpiece else Res.drawable.ic_achievement_critic_masterpiece_locked
            "critic_demanding" -> if (isUnlocked) Res.drawable.ic_achievement_critic_demanding else Res.drawable.ic_achievement_critic_demanding_locked
            "critic_average" -> if (isUnlocked) Res.drawable.ic_achievement_critic_average else Res.drawable.ic_achievement_critic_average_locked
            "critic_favorites" -> if (isUnlocked) Res.drawable.ic_achievement_critic_favorites else Res.drawable.ic_achievement_critic_favorites_locked
            "critic_favorites_dedicated" -> if (isUnlocked) Res.drawable.ic_achievement_critic_favorites_dedicated else Res.drawable.ic_achievement_critic_favorites_dedicated_locked
            "critic_variety" -> if (isUnlocked) Res.drawable.ic_achievement_critic_variety else Res.drawable.ic_achievement_critic_variety_locked

            "special_after_school" -> if (isUnlocked) Res.drawable.ic_achievement_special_after_school else Res.drawable.ic_achievement_secret_locked

            else -> Res.drawable.ic_achievement_secret_locked
        }
    }
}
