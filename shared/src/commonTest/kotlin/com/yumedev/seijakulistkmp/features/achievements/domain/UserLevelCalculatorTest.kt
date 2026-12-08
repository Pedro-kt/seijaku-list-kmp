package com.yumedev.seijakulistkmp.features.achievements.domain

import com.yumedev.seijakulistkmp.features.achievements.domain.calculator.UserLevelCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UserLevelCalculatorTest {

    @Test
    fun `levels follow the spec table`() {
        assertEquals(1, UserLevelCalculator.calculateLevel(0))
        assertEquals(1, UserLevelCalculator.calculateLevel(99))
        assertEquals(2, UserLevelCalculator.calculateLevel(100))
        assertEquals(2, UserLevelCalculator.calculateLevel(150))
        assertEquals(3, UserLevelCalculator.calculateLevel(250))
        assertEquals(3, UserLevelCalculator.calculateLevel(499))
        assertEquals(4, UserLevelCalculator.calculateLevel(500))
        assertEquals(4, UserLevelCalculator.calculateLevel(849))
        assertEquals(5, UserLevelCalculator.calculateLevel(850))
        assertEquals(5, UserLevelCalculator.calculateLevel(1299))
        assertEquals(6, UserLevelCalculator.calculateLevel(1300))
        assertEquals(6, UserLevelCalculator.calculateLevel(1525))
    }

    @Test
    fun `negative points stay at level one`() {
        assertEquals(1, UserLevelCalculator.calculateLevel(-10))
        assertEquals(100, UserLevelCalculator.calculatePointsToNextLevel(-10))
        assertEquals(0f, UserLevelCalculator.calculateProgressToNextLevel(-10))
    }

    @Test
    fun `max level is six and reachable with the full catalog`() {
        assertEquals(6, UserLevelCalculator.MAX_LEVEL)
        assertTrue(UserLevelCalculator.isMaxLevel(UserLevelCalculator.calculateLevel(1525)))
        assertFalse(UserLevelCalculator.isMaxLevel(5))
    }

    @Test
    fun `points to next level are never negative`() {
        assertEquals(100, UserLevelCalculator.calculatePointsToNextLevel(0))
        assertEquals(100, UserLevelCalculator.calculatePointsToNextLevel(150))
        assertEquals(1, UserLevelCalculator.calculatePointsToNextLevel(1299))
        assertEquals(0, UserLevelCalculator.calculatePointsToNextLevel(1300))
        assertEquals(0, UserLevelCalculator.calculatePointsToNextLevel(1525))
    }

    @Test
    fun `progress stays between zero and one and is full at max level`() {
        assertEquals(0f, UserLevelCalculator.calculateProgressToNextLevel(0))
        assertEquals(0.5f, UserLevelCalculator.calculateProgressToNextLevel(50))
        assertEquals(1f / 3f, UserLevelCalculator.calculateProgressToNextLevel(150), 0.0001f)
        assertEquals(0f, UserLevelCalculator.calculateProgressToNextLevel(250))
        assertEquals(1f, UserLevelCalculator.calculateProgressToNextLevel(1300))
        assertEquals(1f, UserLevelCalculator.calculateProgressToNextLevel(1525))
    }
}
