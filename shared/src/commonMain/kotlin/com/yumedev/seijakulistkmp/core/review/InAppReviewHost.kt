package com.yumedev.seijakulistkmp.core.review

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

interface InAppReviewLauncher {
    suspend fun launch()
}

@Composable
expect fun rememberInAppReviewLauncher(): InAppReviewLauncher?

expect val isStoreListingAvailable: Boolean

@Composable
expect fun rememberStoreListingOpener(): () -> Unit

private const val CONFIRMATION_DELAY_MILLIS = 1_500L

@Composable
fun InAppReviewHost(
    requests: ReviewRequests,
    onPrompted: () -> Unit
) {
    val launcher = rememberInAppReviewLauncher() ?: return
    LaunchedEffect(launcher, requests) {
        requests.events.collect {
            try {
                delay(CONFIRMATION_DELAY_MILLIS)
                try {
                    launcher.launch()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                }
                onPrompted()
            } finally {
                requests.release()
            }
        }
    }
}
