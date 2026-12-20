package com.yumedev.seijakulistkmp.di

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.features.settings.data.repository.SettingsRepositoryImpl
import com.yumedev.seijakulistkmp.features.settings.domain.repository.SettingsRepository
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetAiringNotificationsUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetCardTypeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetHapticsEnabledUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetLanguageModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetSfwModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeVariantUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetAiringNotificationsUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetCardTypeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetHapticsEnabledUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetLanguageModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetSfwModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetThemeModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.SetThemeVariantUseCase
import com.yumedev.seijakulistkmp.features.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val settingsModule = module {
    single<ObservableSettings> { get<Settings>() as ObservableSettings }

    single { SettingsRepositoryImpl(get()) } bind SettingsRepository::class

    factoryOf(::GetThemeModeUseCase)
    factoryOf(::SetThemeModeUseCase)
    factoryOf(::GetThemeVariantUseCase)
    factoryOf(::SetThemeVariantUseCase)
    factoryOf(::GetLanguageModeUseCase)
    factoryOf(::SetLanguageModeUseCase)
    factoryOf(::GetSfwModeUseCase)
    factoryOf(::SetSfwModeUseCase)
    factoryOf(::GetCardTypeUseCase)
    factoryOf(::SetCardTypeUseCase)
    factoryOf(::GetAiringNotificationsUseCase)
    factoryOf(::SetAiringNotificationsUseCase)
    factoryOf(::GetHapticsEnabledUseCase)
    factoryOf(::SetHapticsEnabledUseCase)

    viewModel {
        SettingsViewModel(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            get()
        )
    }
}
