package com.yumedev.seijakulistkmp.core.review

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.play.core.ktx.launchReview
import com.google.android.play.core.ktx.requestReview
import com.google.android.play.core.review.ReviewManagerFactory

@Composable
actual fun rememberInAppReviewLauncher(): InAppReviewLauncher? {
    val activity = LocalContext.current as? Activity ?: return null
    return remember(activity) {
        object : InAppReviewLauncher {
            override suspend fun launch() {
                val manager = ReviewManagerFactory.create(activity)
                val reviewInfo = manager.requestReview()
                manager.launchReview(activity, reviewInfo)
            }
        }
    }
}

actual val isStoreListingAvailable: Boolean = true

@Composable
actual fun rememberStoreListingOpener(): () -> Unit {
    val context = LocalContext.current
    return remember(context) { { openStoreListing(context) } }
}

private fun openStoreListing(context: Context) {
    val packageName = context.packageName
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(marketIntent)
    } catch (_: ActivityNotFoundException) {
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(webIntent) }
    }
}
