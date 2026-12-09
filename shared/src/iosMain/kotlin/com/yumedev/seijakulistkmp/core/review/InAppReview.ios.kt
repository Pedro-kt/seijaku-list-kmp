package com.yumedev.seijakulistkmp.core.review

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIWindowScene

@Composable
actual fun rememberInAppReviewLauncher(): InAppReviewLauncher? = remember {
    object : InAppReviewLauncher {
        override suspend fun launch() {
            val scene = UIApplication.sharedApplication.connectedScenes
                .filterIsInstance<UIWindowScene>()
                .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
                ?: return
            SKStoreReviewController.requestReviewInScene(scene)
        }
    }
}

actual val isStoreListingAvailable: Boolean = false

@Composable
actual fun rememberStoreListingOpener(): () -> Unit = remember { {} }

class StaticInAppReviewFeatureFlag(private val enabled: Boolean) : InAppReviewFeatureFlag {
    override fun isEnabled(): Boolean = enabled
}
