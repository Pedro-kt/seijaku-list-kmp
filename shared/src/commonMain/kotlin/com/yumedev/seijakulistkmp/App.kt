package com.yumedev.seijakulistkmp

import com.yumedev.seijakulistkmp.core.review.InAppReviewHost
import com.yumedev.seijakulistkmp.core.review.MarkReviewPromptedUseCase
import com.yumedev.seijakulistkmp.core.review.RecordAppLaunchUseCase
import com.yumedev.seijakulistkmp.core.review.ReviewRequests
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.AchievementsBootstrapUseCase
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.CompletePendingAccountCleanupUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UploadPendingProfileInfoUseCase
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaMetadataBackfillScheduler
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.CompletePendingLogoutCleanupUseCase
import com.yumedev.seijakulistkmp.features.main.presentation.MainScreen
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MalIdBackfillScheduler
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeMode
import com.yumedev.seijakulistkmp.features.settings.domain.model.ThemeVariant
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeModeUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetHapticsEnabledUseCase
import com.yumedev.seijakulistkmp.features.settings.domain.usecase.GetThemeVariantUseCase
import com.yumedev.seijakulistkmp.ui.theme.ProvideResponsiveValues
import com.yumedev.seijakulistkmp.ui.theme.SeijakuTheme
import com.yumedev.seijakulistkmp.ui.theme.rememberWindowSizeClass
import org.koin.compose.KoinContext
import com.yumedev.seijakulistkmp.core.haptics.ProvideAppHaptics
import com.yumedev.seijakulistkmp.core.utils.SystemBarsAppearance
import com.yumedev.seijakulistkmp.core.utils.rememberReduceMotion
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory())
            }
            .crossfade(true)
            .build()
    }

    KoinContext {
        val getThemeModeUseCase: GetThemeModeUseCase = koinInject()
        val getThemeVariantUseCase: GetThemeVariantUseCase = koinInject()
        val getHapticsEnabledUseCase: GetHapticsEnabledUseCase = koinInject()
        val mediaListSyncScheduler: MediaListSyncScheduler = koinInject()
        val malIdBackfillScheduler: MalIdBackfillScheduler = koinInject()
        val completePendingLogoutCleanup: CompletePendingLogoutCleanupUseCase = koinInject()
        val completePendingAccountCleanup: CompletePendingAccountCleanupUseCase = koinInject()
        val achievementsBootstrap: AchievementsBootstrapUseCase = koinInject()
        val mediaMetadataBackfillScheduler: MediaMetadataBackfillScheduler = koinInject()
        val uploadPendingProfileInfo: UploadPendingProfileInfoUseCase = koinInject()
        val recordAppLaunch: RecordAppLaunchUseCase = koinInject()
        val markReviewPrompted: MarkReviewPromptedUseCase = koinInject()
        val reviewRequests: ReviewRequests = koinInject()

        LaunchedEffect(Unit) {
            completePendingLogoutCleanup()
        }

        LaunchedEffect(Unit) {
            completePendingAccountCleanup()
        }

        LaunchedEffect(Unit) {
            achievementsBootstrap()
        }

        LaunchedEffect(Unit) {
            uploadPendingProfileInfo()
        }

        LaunchedEffect(Unit) {
            recordAppLaunch()
        }

        InAppReviewHost(
            requests = reviewRequests,
            onPrompted = { markReviewPrompted() }
        )

        LifecycleEventEffect(Lifecycle.Event.ON_START) {
            mediaListSyncScheduler.flushInBackground()
            malIdBackfillScheduler.runInBackground()
            mediaMetadataBackfillScheduler.runInBackground()
            achievementsBootstrap.onAppForeground()
        }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
            mediaListSyncScheduler.flushInBackground()
        }

        val themeMode by getThemeModeUseCase().collectAsState(initial = ThemeMode.SYSTEM)
        val themeVariant by getThemeVariantUseCase().collectAsState(initial = ThemeVariant.SUMI)
        val hapticsEnabledFlow = remember(getHapticsEnabledUseCase) { getHapticsEnabledUseCase() }
        val hapticsEnabled by hapticsEnabledFlow.collectAsState(initial = true)
        val isSystemInDark = isSystemInDarkTheme()

        val darkTheme = when (themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> isSystemInDark
        }

        SystemBarsAppearance(darkTheme = darkTheme)

        SeijakuTheme(
            darkTheme = darkTheme,
            themeVariant = themeVariant,
            reduceMotion = rememberReduceMotion()
        ) {
            BoxWithConstraints {
                val density = LocalDensity.current
                val widthDp = with(density) {
                    constraints.maxWidth.toDp().value.toInt()
                }
                val windowSizeClass = rememberWindowSizeClass(widthDp)

                ProvideResponsiveValues(windowSizeClass) {
                    ProvideAppHaptics(enabled = hapticsEnabled) {
                        Navigator(MainScreen()) { navigator ->
                            SlideTransition(navigator)
                        }
                    }
                }
            }
        }
    }
}
