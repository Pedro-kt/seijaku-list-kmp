package com.yumedev.seijakulistkmp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.yumedev.seijakulistkmp.core.utils.LocalReduceMotion
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.ui.theme.colors.AizomeColors
import com.yumedev.seijakulistkmp.ui.theme.colors.LavenderColors
import com.yumedev.seijakulistkmp.ui.theme.colors.MatchaColors
import com.yumedev.seijakulistkmp.ui.theme.colors.MomijiColors
import com.yumedev.seijakulistkmp.ui.theme.colors.OceanColors
import com.yumedev.seijakulistkmp.ui.theme.colors.SakuraColors
import com.yumedev.seijakulistkmp.ui.theme.colors.SumiColors
import com.yumedev.seijakulistkmp.ui.theme.colors.ThemeColors
import com.yumedev.seijakulistkmp.ui.theme.colors.YozoraColors

val LocalExpressiveShapes = staticCompositionLocalOf { expressiveShapes }

private fun getThemeColors(variant: ThemeVariant): ThemeColors {
    return when (variant) {
        ThemeVariant.SUMI -> SumiColors
        ThemeVariant.SAKURA -> SakuraColors
        ThemeVariant.OCEAN -> OceanColors
        ThemeVariant.YOZORA -> YozoraColors
        ThemeVariant.MOMIJI -> MomijiColors
        ThemeVariant.MATCHA -> MatchaColors
        ThemeVariant.AIZOME -> AizomeColors
        ThemeVariant.LAVENDER -> LavenderColors
    }
}

@Composable
fun SeijakuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeVariant: ThemeVariant = ThemeVariant.SUMI,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val themeColors = getThemeColors(themeVariant)
    val colorScheme = if (darkTheme) themeColors.darkColorScheme() else themeColors.lightColorScheme()
    val statusColors = if (darkTheme) themeColors.statusColorsDark else themeColors.statusColorsLight

    CompositionLocalProvider(
        LocalExpressiveShapes provides expressiveShapes,
        LocalStatusColors provides statusColors,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = if (reduceMotion) MotionScheme.standard() else MotionScheme.expressive(),
            typography = SeijakuTypography(),
            shapes = material3Shapes,
            content = content,
        )
    }
}

object SeijakuTheme {
    val shapes: ExpressiveShapes
        @Composable
        get() = LocalExpressiveShapes.current

    val statusColors: StatusColors
        @Composable
        get() = LocalStatusColors.current
}
