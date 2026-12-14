package com.yumedev.seijakulistkmp.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class WavyAmplitudeTest {

    @Test
    fun zeroProgressIsFlat() {
        assertEquals(0f, wavyAmplitude(0f, reduceMotion = false))
    }

    @Test
    fun negativeProgressIsFlat() {
        assertEquals(0f, wavyAmplitude(-0.2f, reduceMotion = false))
    }

    @Test
    fun completeProgressIsFlat() {
        assertEquals(0f, wavyAmplitude(1f, reduceMotion = false))
        assertEquals(0f, wavyAmplitude(1.5f, reduceMotion = false))
    }

    @Test
    fun nanProgressIsFlat() {
        assertEquals(0f, wavyAmplitude(Float.NaN, reduceMotion = false))
    }

    @Test
    fun partialProgressIsWavy() {
        listOf(0.01f, 0.05f, 0.5f, 0.95f, 0.99f).forEach { progress ->
            assertEquals(1f, wavyAmplitude(progress, reduceMotion = false))
        }
    }

    @Test
    fun reduceMotionIsAlwaysFlat() {
        listOf(0f, 0.01f, 0.5f, 0.99f, 1f).forEach { progress ->
            assertEquals(0f, wavyAmplitude(progress, reduceMotion = true))
        }
    }
}
