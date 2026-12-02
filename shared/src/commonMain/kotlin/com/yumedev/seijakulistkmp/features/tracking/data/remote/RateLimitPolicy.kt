package com.yumedev.seijakulistkmp.features.tracking.data.remote

object RateLimitPolicy {
    const val MAX_RETRIES = 3
    private const val DEFAULT_DELAY_SECONDS = 60L
    private const val MIN_DELAY_SECONDS = 1L
    private const val MAX_DELAY_SECONDS = 65L

    fun retryDelayMs(retryAfterHeader: String?): Long {
        val seconds = retryAfterHeader?.trim()?.toLongOrNull()
            ?.coerceIn(MIN_DELAY_SECONDS, MAX_DELAY_SECONDS)
            ?: DEFAULT_DELAY_SECONDS
        return seconds * 1000L
    }
}
