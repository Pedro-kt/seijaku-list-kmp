package com.yumedev.seijakulistkmp.core.review

import kotlin.concurrent.Volatile
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class ReviewPromptState(
    val firstLaunchMillis: Long?,
    val launchCount: Int,
    val lastPromptMillis: Long?
)

object ReviewPromptPolicy {
    const val MIN_DAYS_SINCE_FIRST_LAUNCH = 3
    const val MIN_LAUNCHES = 5
    const val DAYS_BETWEEN_PROMPTS = 90
    private const val DAY_MILLIS = 24L * 60 * 60 * 1000

    fun shouldRequest(state: ReviewPromptState, enabled: Boolean, nowMillis: Long): Boolean {
        if (!enabled) return false
        val firstLaunch = state.firstLaunchMillis ?: return false
        if (nowMillis - firstLaunch < MIN_DAYS_SINCE_FIRST_LAUNCH * DAY_MILLIS) return false
        if (state.launchCount < MIN_LAUNCHES) return false
        val lastPrompt = state.lastPromptMillis ?: return true
        return nowMillis - lastPrompt >= DAYS_BETWEEN_PROMPTS * DAY_MILLIS
    }
}

interface ReviewPromptStore {
    fun read(): ReviewPromptState
    fun recordLaunch(nowMillis: Long)
    fun markPrompted(nowMillis: Long)
}

interface InAppReviewFeatureFlag {
    fun isEnabled(): Boolean

    companion object {
        const val REMOTE_KEY = "in_app_review_enabled"
    }
}

class ReviewRequests {
    private val flow = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_LATEST)
    @Volatile
    private var pending = false

    val events: SharedFlow<Unit> = flow.asSharedFlow()

    fun request(): Boolean {
        if (pending || flow.subscriptionCount.value == 0) return false
        pending = flow.tryEmit(Unit)
        return pending
    }

    fun release() {
        pending = false
    }
}
