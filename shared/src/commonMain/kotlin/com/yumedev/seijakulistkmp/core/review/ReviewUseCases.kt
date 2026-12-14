package com.yumedev.seijakulistkmp.core.review

import kotlinx.datetime.Clock

private val systemNow: () -> Long = { Clock.System.now().toEpochMilliseconds() }

class RequestReviewIfEligibleUseCase(
    private val store: ReviewPromptStore,
    private val featureFlag: InAppReviewFeatureFlag,
    private val requests: ReviewRequests,
    private val now: () -> Long = systemNow
) {
    operator fun invoke(): Boolean = runCatching {
        ReviewPromptPolicy.shouldRequest(store.read(), featureFlag.isEnabled(), now()) && requests.request()
    }.getOrDefault(false)
}

class RecordAppLaunchUseCase(
    private val store: ReviewPromptStore,
    private val now: () -> Long = systemNow
) {
    operator fun invoke() {
        runCatching { store.recordLaunch(now()) }
    }
}

class MarkReviewPromptedUseCase(
    private val store: ReviewPromptStore,
    private val now: () -> Long = systemNow
) {
    operator fun invoke() {
        runCatching { store.markPrompted(now()) }
    }
}
