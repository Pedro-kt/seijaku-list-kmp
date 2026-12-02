package com.yumedev.seijakulistkmp.features.tracking.data.remote

import kotlin.test.Test
import kotlin.test.assertEquals

class RateLimitPolicyTest {

    @Test
    fun nullHeaderUsesDefaultDelay() {
        assertEquals(60_000L, RateLimitPolicy.retryDelayMs(null))
    }

    @Test
    fun validHeaderIsConvertedToMilliseconds() {
        assertEquals(5_000L, RateLimitPolicy.retryDelayMs("5"))
    }

    @Test
    fun zeroIsClampedToMinimum() {
        assertEquals(1_000L, RateLimitPolicy.retryDelayMs("0"))
    }

    @Test
    fun largeValueIsClampedToMaximum() {
        assertEquals(65_000L, RateLimitPolicy.retryDelayMs("999"))
    }

    @Test
    fun invalidHeaderUsesDefaultDelay() {
        assertEquals(60_000L, RateLimitPolicy.retryDelayMs("abc"))
    }
}
