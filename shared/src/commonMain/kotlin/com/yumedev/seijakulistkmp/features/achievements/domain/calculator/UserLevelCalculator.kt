package com.yumedev.seijakulistkmp.features.achievements.domain.calculator

import kotlin.math.pow

object UserLevelCalculator {

    private const val BASE_POINTS = 100
    private const val EXPONENT = 1.5

    fun calculateLevel(totalPoints: Int): Int {
        if (totalPoints < 0) return 1

        var currentLevel = 1
        var pointsRequired = 0

        while (totalPoints >= pointsRequired) {
            currentLevel++
            pointsRequired = calculatePointsForLevel(currentLevel)
        }

        return currentLevel - 1
    }

    fun calculatePointsToNextLevel(currentLevel: Int, totalPoints: Int): Int {
        val pointsForNextLevel = calculatePointsForLevel(currentLevel + 1)
        val pointsForCurrentLevel = calculatePointsForLevel(currentLevel)
        val progressInCurrentLevel = totalPoints - pointsForCurrentLevel

        return pointsForNextLevel - pointsForCurrentLevel - progressInCurrentLevel
    }

    fun calculateProgressToNextLevel(currentLevel: Int, totalPoints: Int): Float {
        val pointsForCurrentLevel = calculatePointsForLevel(currentLevel)
        val pointsForNextLevel = calculatePointsForLevel(currentLevel + 1)
        val totalPointsNeeded = pointsForNextLevel - pointsForCurrentLevel
        val currentProgress = totalPoints - pointsForCurrentLevel

        return if (totalPointsNeeded > 0) {
            (currentProgress.toFloat() / totalPointsNeeded.toFloat()).coerceIn(0f, 1f)
        } else {
            1f
        }
    }

    private fun calculatePointsForLevel(level: Int): Int {
        if (level <= 1) return 0

        var totalPoints = 0
        for (i in 2..level) {
            totalPoints += (BASE_POINTS * i.toDouble().pow(EXPONENT)).toInt()
        }

        return totalPoints
    }
}
