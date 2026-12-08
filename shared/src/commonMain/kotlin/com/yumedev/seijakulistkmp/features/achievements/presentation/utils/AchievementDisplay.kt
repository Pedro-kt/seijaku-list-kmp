package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import androidx.compose.runtime.Composable
import com.yumedev.seijakulistkmp.features.achievements.domain.models.AchievementTier
import com.yumedev.seijakulistkmp.features.achievements.domain.models.UserAchievement
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.achievements_category_completista
import seijakulistkmp.shared.generated.resources.achievements_category_critico
import seijakulistkmp.shared.generated.resources.achievements_category_especiales
import seijakulistkmp.shared.generated.resources.achievements_category_explorador
import seijakulistkmp.shared.generated.resources.achievements_category_maratonista
import seijakulistkmp.shared.generated.resources.achievements_date_format
import seijakulistkmp.shared.generated.resources.achievements_secret_description
import seijakulistkmp.shared.generated.resources.achievements_secret_name
import seijakulistkmp.shared.generated.resources.achievements_tier_bronze
import seijakulistkmp.shared.generated.resources.achievements_tier_diamond
import seijakulistkmp.shared.generated.resources.achievements_tier_gold
import seijakulistkmp.shared.generated.resources.achievements_tier_none
import seijakulistkmp.shared.generated.resources.achievements_tier_platinum
import seijakulistkmp.shared.generated.resources.achievements_tier_silver
import seijakulistkmp.shared.generated.resources.month_april
import seijakulistkmp.shared.generated.resources.month_august
import seijakulistkmp.shared.generated.resources.month_december
import seijakulistkmp.shared.generated.resources.month_february
import seijakulistkmp.shared.generated.resources.month_january
import seijakulistkmp.shared.generated.resources.month_july
import seijakulistkmp.shared.generated.resources.month_june
import seijakulistkmp.shared.generated.resources.month_march
import seijakulistkmp.shared.generated.resources.month_may
import seijakulistkmp.shared.generated.resources.month_november
import seijakulistkmp.shared.generated.resources.month_october
import seijakulistkmp.shared.generated.resources.month_september

val UserAchievement.isHidden: Boolean
    get() = achievement.isSecret && !isUnlocked

@Composable
fun achievementName(userAchievement: UserAchievement): String =
    if (userAchievement.isHidden) {
        stringResource(Res.string.achievements_secret_name)
    } else {
        getAchievementString(userAchievement.achievement.nameKey)
    }

@Composable
fun achievementDescription(userAchievement: UserAchievement): String =
    if (userAchievement.isHidden) {
        stringResource(Res.string.achievements_secret_description)
    } else {
        getAchievementString(userAchievement.achievement.descriptionKey)
    }

@Composable
fun tierLabel(tier: AchievementTier): String = stringResource(
    when (tier) {
        AchievementTier.NONE -> Res.string.achievements_tier_none
        AchievementTier.BRONZE -> Res.string.achievements_tier_bronze
        AchievementTier.SILVER -> Res.string.achievements_tier_silver
        AchievementTier.GOLD -> Res.string.achievements_tier_gold
        AchievementTier.PLATINUM -> Res.string.achievements_tier_platinum
        AchievementTier.DIAMOND -> Res.string.achievements_tier_diamond
    }
)

@Composable
fun formatUnlockDate(instant: Instant): String {
    val date = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val month = stringResource(
        when (date.monthNumber) {
            1 -> Res.string.month_january
            2 -> Res.string.month_february
            3 -> Res.string.month_march
            4 -> Res.string.month_april
            5 -> Res.string.month_may
            6 -> Res.string.month_june
            7 -> Res.string.month_july
            8 -> Res.string.month_august
            9 -> Res.string.month_september
            10 -> Res.string.month_october
            11 -> Res.string.month_november
            else -> Res.string.month_december
        }
    )
    return stringResource(Res.string.achievements_date_format, month, date.dayOfMonth, date.year)
}

@Composable
fun categoryLabel(categoryId: String): String = when (categoryId) {
    "explorador" -> stringResource(Res.string.achievements_category_explorador)
    "maratonista" -> stringResource(Res.string.achievements_category_maratonista)
    "completista" -> stringResource(Res.string.achievements_category_completista)
    "critico" -> stringResource(Res.string.achievements_category_critico)
    "especiales" -> stringResource(Res.string.achievements_category_especiales)
    else -> categoryId
}
