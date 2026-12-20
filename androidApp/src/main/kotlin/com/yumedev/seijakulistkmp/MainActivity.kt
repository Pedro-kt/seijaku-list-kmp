package com.yumedev.seijakulistkmp

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.animation.PathInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import com.yumedev.seijakulistkmp.core.utils.reapplySystemBarsAppearance
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabaseBuilder
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setOnExitAnimationListener(::animateSplashExit)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        TrackingDatabaseBuilder.initialize(applicationContext)

        setContent {
            App()
        }
    }

    private fun animateSplashExit(provider: SplashScreenViewProvider) {
        reapplySystemBarsAppearance()
        val iconAnimationEnd = provider.iconAnimationStartMillis + provider.iconAnimationDurationMillis
        val remaining = (iconAnimationEnd - SystemClock.uptimeMillis()).coerceIn(0L, MAX_ICON_WAIT_MS)
        val interpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)

        provider.iconView.animate()
            .scaleX(SPLASH_EXIT_ICON_SCALE)
            .scaleY(SPLASH_EXIT_ICON_SCALE)
            .setStartDelay(remaining)
            .setDuration(SPLASH_EXIT_DURATION_MS)
            .setInterpolator(interpolator)
            .start()

        provider.view.animate()
            .alpha(0f)
            .setStartDelay(remaining)
            .setDuration(SPLASH_EXIT_DURATION_MS)
            .setInterpolator(interpolator)
            .withEndAction {
                provider.remove()
                reapplySystemBarsAppearance()
            }
            .start()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(applyLanguage(newBase))
    }

    private fun applyLanguage(context: Context): Context {
        val prefsName = "${context.packageName}_preferences"
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val languageModeName = prefs.getString("language_mode", "SYSTEM") ?: "SYSTEM"

        val systemLocale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0].language
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale.language
        }

        val languageCode = when (languageModeName) {
            "ENGLISH" -> "en"
            "SPANISH" -> "es"
            "SYSTEM" -> if (systemLocale == "es") "es" else "en"
            else -> if (systemLocale == "es") "es" else "en"
        }

        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)

        return context.createConfigurationContext(configuration)
    }
}

private const val SPLASH_EXIT_DURATION_MS = 220L
private const val SPLASH_EXIT_ICON_SCALE = 1.12f
private const val MAX_ICON_WAIT_MS = 700L

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
