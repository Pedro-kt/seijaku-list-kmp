package com.yumedev.seijakulistkmp.core.review

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberInAppReviewLauncher(): InAppReviewLauncher? = null

actual val isStoreListingAvailable: Boolean = false

@Composable
actual fun rememberStoreListingOpener(): () -> Unit = remember { {} }

class StaticInAppReviewFeatureFlag(private val enabled: Boolean) : InAppReviewFeatureFlag {
    override fun isEnabled(): Boolean = enabled
}
