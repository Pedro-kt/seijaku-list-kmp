package com.yumedev.seijakulistkmp.core.utils

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

private val LightNavigationScrim = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
private val DarkNavigationScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

@Volatile
private var lastDarkTheme: Boolean? = null

@Composable
actual fun SystemBarsAppearance(darkTheme: Boolean) {
    val activity = LocalContext.current.findComponentActivity() ?: return
    LaunchedEffect(activity, darkTheme) {
        lastDarkTheme = darkTheme
        activity.applySystemBars(darkTheme)
    }
}

fun ComponentActivity.reapplySystemBarsAppearance() {
    val darkTheme = lastDarkTheme ?: isSystemInDarkMode()
    applySystemBars(darkTheme)
}

private fun ComponentActivity.applySystemBars(darkTheme: Boolean) {
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.auto(
            lightScrim = Color.TRANSPARENT,
            darkScrim = Color.TRANSPARENT
        ) { darkTheme },
        navigationBarStyle = SystemBarStyle.auto(
            lightScrim = LightNavigationScrim,
            darkScrim = DarkNavigationScrim
        ) { darkTheme }
    )
}

private fun Context.isSystemInDarkMode(): Boolean =
    (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
