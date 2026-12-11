package com.yumedev.seijakulistkmp.features.settings.data.repository

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import com.yumedev.seijakulistkmp.features.settings.domain.model.LanguageMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.settings.domain.repository.SettingsRepository
import com.yumedev.seijakulistkmp.features.tracking.presentation.components.MediaListCardType
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(
    private val settings: ObservableSettings,
    flowDispatcher: CoroutineDispatcher? = null
) : SettingsRepository {

    private val flowSettings = flowDispatcher?.let { settings.toFlowSettings(it) } ?: settings.toFlowSettings()

    override fun getThemeMode(): Flow<ThemeMode> {
        return flowSettings.getStringFlow(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
            .map { themeName ->
                try {
                    ThemeMode.valueOf(themeName)
                } catch (e: IllegalArgumentException) {
                    ThemeMode.SYSTEM
                }
            }
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        settings.putString(KEY_THEME_MODE, themeMode.name)
    }

    override fun getThemeVariant(): Flow<ThemeVariant> {
        return flowSettings.getStringFlow(KEY_THEME_VARIANT, ThemeVariant.SUMI.name)
            .map { variantName ->
                try {
                    ThemeVariant.valueOf(variantName)
                } catch (e: IllegalArgumentException) {
                    ThemeVariant.SUMI
                }
            }
    }

    override suspend fun setThemeVariant(themeVariant: ThemeVariant) {
        settings.putString(KEY_THEME_VARIANT, themeVariant.name)
    }

    override fun getLanguageMode(): Flow<LanguageMode> {
        return flowSettings.getStringFlow(KEY_LANGUAGE_MODE, LanguageMode.SYSTEM.name)
            .map { languageName ->
                try {
                    LanguageMode.valueOf(languageName)
                } catch (e: IllegalArgumentException) {
                    LanguageMode.SYSTEM
                }
            }
    }

    override suspend fun setLanguageMode(languageMode: LanguageMode) {
        settings.putString(KEY_LANGUAGE_MODE, languageMode.name)
    }

    override fun getSfwMode(): Flow<Boolean> {
        return flowSettings.getBooleanFlow(KEY_SFW_MODE, true)
    }

    override suspend fun setSfwMode(enabled: Boolean) {
        settings.putBoolean(KEY_SFW_MODE, enabled)
    }

    override fun getCardType(): Flow<MediaListCardType> {
        return flowSettings.getStringFlow(KEY_CARD_TYPE, "Compact")
            .map { cardTypeName ->
                when (cardTypeName) {
                    "Compact" -> MediaListCardType.Compact
                    "Grid" -> MediaListCardType.Grid
                    else -> MediaListCardType.Compact
                }
            }
    }

    override suspend fun setCardType(cardType: MediaListCardType) {
        val cardTypeName = when (cardType) {
            is MediaListCardType.Compact -> "Compact"
            is MediaListCardType.Grid -> "Grid"
        }
        settings.putString(KEY_CARD_TYPE, cardTypeName)
    }

    override fun getAiringNotifications(): Flow<Boolean> {
        return flowSettings.getBooleanFlow(KEY_AIRING_NOTIFICATIONS, false)
    }

    override suspend fun setAiringNotifications(enabled: Boolean) {
        settings.putBoolean(KEY_AIRING_NOTIFICATIONS, enabled)
    }

    override fun getHapticsEnabled(): Flow<Boolean> {
        return flowSettings.getBooleanFlow(KEY_HAPTICS_ENABLED, true)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        settings.putBoolean(KEY_HAPTICS_ENABLED, enabled)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_THEME_VARIANT = "theme_variant"
        private const val KEY_LANGUAGE_MODE = "language_mode"
        private const val KEY_SFW_MODE = "sfw_mode"
        private const val KEY_CARD_TYPE = "card_type"
        private const val KEY_AIRING_NOTIFICATIONS = "airing_notifications"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    }
}
