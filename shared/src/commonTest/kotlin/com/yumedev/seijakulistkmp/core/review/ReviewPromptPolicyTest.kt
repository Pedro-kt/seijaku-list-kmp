package com.yumedev.seijakulistkmp.core.review

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReviewPromptPolicyTest {

    private val now = 1_000L * DAY_MILLIS

    @Test
    fun requestsWhenEveryConditionIsMet() {
        assertTrue(ReviewPromptPolicy.shouldRequest(eligibleState(now), enabled = true, nowMillis = now))
    }

    @Test
    fun exactThresholdsAreEnough() {
        val state = ReviewPromptState(
            firstLaunchMillis = now - 3 * DAY_MILLIS,
            launchCount = 5,
            lastPromptMillis = now - 90 * DAY_MILLIS
        )

        assertTrue(ReviewPromptPolicy.shouldRequest(state, enabled = true, nowMillis = now))
    }

    @Test
    fun doesNotRequestBeforeThreeDays() {
        val state = eligibleState(now).copy(firstLaunchMillis = now - 3 * DAY_MILLIS + 1)

        assertFalse(ReviewPromptPolicy.shouldRequest(state, enabled = true, nowMillis = now))
    }

    @Test
    fun doesNotRequestWithFewerThanFiveLaunches() {
        val state = eligibleState(now).copy(launchCount = 4)

        assertFalse(ReviewPromptPolicy.shouldRequest(state, enabled = true, nowMillis = now))
    }

    @Test
    fun doesNotRequestWithinNinetyDaysOfTheLastPrompt() {
        val state = eligibleState(now).copy(lastPromptMillis = now - 90 * DAY_MILLIS + 1)

        assertFalse(ReviewPromptPolicy.shouldRequest(state, enabled = true, nowMillis = now))
    }

    @Test
    fun doesNotRequestWhenTheFlagIsOff() {
        assertFalse(ReviewPromptPolicy.shouldRequest(eligibleState(now), enabled = false, nowMillis = now))
    }

    @Test
    fun doesNotRequestWithoutAFirstLaunch() {
        val state = eligibleState(now).copy(firstLaunchMillis = null)

        assertFalse(ReviewPromptPolicy.shouldRequest(state, enabled = true, nowMillis = now))
    }
}
