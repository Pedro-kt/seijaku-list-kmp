package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.features.detail.presentation.utils.DetailFormatters
import kotlin.test.Test
import kotlin.test.assertEquals

class DetailFormattersTest {

    private fun countdown(seconds: Long) = DetailFormatters.formatCountdown(seconds, "d", "h", "m")

    @Test
    fun countdownShowsDaysAndHours() {
        assertEquals("2d 4h", countdown(2 * 86_400L + 4 * 3_600L + 30 * 60L))
    }

    @Test
    fun countdownDropsZeroParts() {
        assertEquals("1d", countdown(86_400L))
        assertEquals("3h", countdown(3 * 3_600L))
    }

    @Test
    fun countdownShowsHoursAndMinutes() {
        assertEquals("3h 20m", countdown(3 * 3_600L + 20 * 60L))
    }

    @Test
    fun countdownRoundsUpToTheNextMinute() {
        assertEquals("1m", countdown(5L))
        assertEquals("15m", countdown(14 * 60L + 1))
    }

    @Test
    fun countdownDecreasesAsTimePasses() {
        val airingAt = 10_000L
        assertEquals("2h 47m", countdown(DetailFormatters.secondsUntil(airingAt, nowSeconds = 0L)))
        assertEquals("1h 47m", countdown(DetailFormatters.secondsUntil(airingAt, nowSeconds = 3_600L)))
    }

    @Test
    fun metadataSkipsMissingParts() {
        assertEquals("TV · Finished", DetailFormatters.joinMetadata(listOf("TV", null, " ", "Finished")))
        assertEquals("", DetailFormatters.joinMetadata(listOf(null, null)))
    }
}
