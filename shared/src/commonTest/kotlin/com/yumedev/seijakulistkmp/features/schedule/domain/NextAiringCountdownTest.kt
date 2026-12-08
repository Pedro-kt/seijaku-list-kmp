package com.yumedev.seijakulistkmp.features.schedule.domain

import com.yumedev.seijakulistkmp.features.schedule.domain.model.CountdownUnit
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiringCountdown
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NextAiringCountdownTest {

    private val now = 1_000_000L
    private val minute = 60L
    private val hour = 60 * minute
    private val day = 24 * hour

    @Test
    fun `less than an hour shows minutes rounded down`() {
        assertEquals(NextAiringCountdown(40, CountdownUnit.MINUTES), NextAiringCountdown.of(now + 40 * minute + 59, now))
        assertEquals(NextAiringCountdown(59, CountdownUnit.MINUTES), NextAiringCountdown.of(now + hour - 1, now))
    }

    @Test
    fun `less than a minute shows one minute`() {
        assertEquals(NextAiringCountdown(1, CountdownUnit.MINUTES), NextAiringCountdown.of(now + 30, now))
    }

    @Test
    fun `less than a day shows hours rounded down`() {
        assertEquals(NextAiringCountdown(1, CountdownUnit.HOURS), NextAiringCountdown.of(now + hour, now))
        assertEquals(NextAiringCountdown(2, CountdownUnit.HOURS), NextAiringCountdown.of(now + 2 * hour + 40 * minute, now))
        assertEquals(NextAiringCountdown(23, CountdownUnit.HOURS), NextAiringCountdown.of(now + 23 * hour + 50 * minute, now))
    }

    @Test
    fun `a day or more shows days rounded down`() {
        assertEquals(NextAiringCountdown(1, CountdownUnit.DAYS), NextAiringCountdown.of(now + day, now))
        assertEquals(NextAiringCountdown(6, CountdownUnit.DAYS), NextAiringCountdown.of(now + 6 * day + 5 * hour, now))
        assertEquals(NextAiringCountdown(12, CountdownUnit.DAYS), NextAiringCountdown.of(now + 12 * day, now))
    }

    @Test
    fun `aired or airing now has no countdown`() {
        assertNull(NextAiringCountdown.of(now, now))
        assertNull(NextAiringCountdown.of(now - 10, now))
    }
}
