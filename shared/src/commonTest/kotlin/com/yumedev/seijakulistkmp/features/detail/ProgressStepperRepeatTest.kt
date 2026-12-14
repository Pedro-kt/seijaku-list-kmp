package com.yumedev.seijakulistkmp.features.detail

import com.yumedev.seijakulistkmp.features.detail.presentation.components.ProgressStepperDefaults
import com.yumedev.seijakulistkmp.features.detail.presentation.components.nextRepeatInterval
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProgressStepperRepeatTest {

    @Test
    fun intervalShrinksWhileHolding() {
        val first = ProgressStepperDefaults.RepeatInitialIntervalMillis
        val second = nextRepeatInterval(first)
        assertTrue(second < first)
    }

    @Test
    fun intervalNeverGoesBelowMinimum() {
        var interval = ProgressStepperDefaults.RepeatInitialIntervalMillis
        repeat(50) { interval = nextRepeatInterval(interval) }
        assertEquals(ProgressStepperDefaults.RepeatMinIntervalMillis, interval)
    }

    @Test
    fun minimumIntervalStaysAtMinimum() {
        val min = ProgressStepperDefaults.RepeatMinIntervalMillis
        assertEquals(min, nextRepeatInterval(min))
    }
}
