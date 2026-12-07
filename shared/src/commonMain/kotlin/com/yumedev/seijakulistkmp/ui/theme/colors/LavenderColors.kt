package com.yumedev.seijakulistkmp.ui.theme.colors

import androidx.compose.ui.graphics.Color
import com.yumedev.seijakulistkmp.ui.theme.StatusColors

object LavenderColors : ThemeColors {
    override val primaryDark = Color(0xFFE7B8F0)
    override val onPrimaryDark = Color(0xFF4A2456)
    override val primaryContainerDark = Color(0xFF633A70)
    override val onPrimaryContainerDark = Color(0xFFF8D8FF)
    override val inversePrimaryDark = Color(0xFF8A4F98)
    override val secondaryDark = Color(0xFFC9A8F5)
    override val onSecondaryDark = Color(0xFF36205A)
    override val secondaryContainerDark = Color(0xFF4D3A78)
    override val onSecondaryContainerDark = Color(0xFFEBDCFF)
    override val tertiaryDark = Color(0xFFA8C8FF)
    override val onTertiaryDark = Color(0xFF12305E)
    override val tertiaryContainerDark = Color(0xFF2E4A7A)
    override val onTertiaryContainerDark = Color(0xFFD6E3FF)
    override val errorDark = Color(0xFFFFB4AB)
    override val onErrorDark = Color(0xFF690005)
    override val errorContainerDark = Color(0xFF93000A)
    override val onErrorContainerDark = Color(0xFFFFDAD6)
    override val surfaceDark = Color(0xFF24244A)
    override val onSurfaceDark = Color(0xFFECEBFF)
    override val surfaceVariantDark = Color(0xFF45467A)
    override val onSurfaceVariantDark = Color(0xFFC4C3E8)
    override val surfaceContainerLowestDark = Color(0xFF1C1C3C)
    override val surfaceContainerLowDark = Color(0xFF2A2A54)
    override val surfaceContainerDark = Color(0xFF30305C)
    override val surfaceContainerHighDark = Color(0xFF3A3A6A)
    override val surfaceContainerHighestDark = Color(0xFF45467A)
    override val outlineDark = Color(0xFF8E8FC0)
    override val outlineVariantDark = Color(0xFF45467A)
    override val inverseSurfaceDark = Color(0xFFECEBFF)
    override val inverseOnSurfaceDark = Color(0xFF2E2E58)

    override val primaryLight = Color(0xFF8E4A9C)
    override val onPrimaryLight = Color(0xFFFFFFFF)
    override val primaryContainerLight = Color(0xFFF6D9FF)
    override val onPrimaryContainerLight = Color(0xFF3A0A48)
    override val inversePrimaryLight = Color(0xFFE7B8F0)
    override val secondaryLight = Color(0xFF6650A8)
    override val onSecondaryLight = Color(0xFFFFFFFF)
    override val secondaryContainerLight = Color(0xFFE6DCFF)
    override val onSecondaryContainerLight = Color(0xFF22104F)
    override val tertiaryLight = Color(0xFF3A5F9E)
    override val onTertiaryLight = Color(0xFFFFFFFF)
    override val tertiaryContainerLight = Color(0xFFD6E3FF)
    override val onTertiaryContainerLight = Color(0xFF0B2350)
    override val errorLight = Color(0xFFBA1A1A)
    override val onErrorLight = Color(0xFFFFFFFF)
    override val errorContainerLight = Color(0xFFFFDAD6)
    override val onErrorContainerLight = Color(0xFF410002)
    override val surfaceLight = Color(0xFFF4F3FF)
    override val onSurfaceLight = Color(0xFF1E1E3F)
    override val surfaceVariantLight = Color(0xFFDCDDF7)
    override val onSurfaceVariantLight = Color(0xFF4A4B72)
    override val surfaceContainerLowestLight = Color(0xFFFFFFFF)
    override val surfaceContainerLowLight = Color(0xFFEDEEFE)
    override val surfaceContainerLight = Color(0xFFE6E8FC)
    override val surfaceContainerHighLight = Color(0xFFDEE1F9)
    override val surfaceContainerHighestLight = Color(0xFFD5D9F5)
    override val outlineLight = Color(0xFF75769E)
    override val outlineVariantLight = Color(0xFFC6C8EA)
    override val inverseSurfaceLight = Color(0xFF2E2E58)
    override val inverseOnSurfaceLight = Color(0xFFEEF0FF)

    override val statusColorsDark = StatusColors(
        current = Color(0xFF8EC5FF),
        completed = Color(0xFF8FE3B0),
        planning = Color(0xFFB9B4D6),
        paused = Color(0xFFFFC59E),
        dropped = Color(0xFFFF9FAE),
    )

    override val statusColorsLight = StatusColors(
        current = Color(0xFF245A9C),
        completed = Color(0xFF1F6640),
        planning = Color(0xFF57527D),
        paused = Color(0xFF88420C),
        dropped = Color(0xFF9C2D42),
    )
}
