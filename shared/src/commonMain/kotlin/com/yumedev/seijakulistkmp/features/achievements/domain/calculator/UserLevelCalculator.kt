package com.yumedev.seijakulistkmp.features.achievements.domain.calculator

object UserLevelCalculator {

    private val LEVEL_THRESHOLDS = intArrayOf(0, 100, 250, 500, 850, 1300)

    val MAX_LEVEL: Int = LEVEL_THRESHOLDS.size

    fun calculateLevel(totalPoints: Int): Int {
        if (totalPoints <= 0) return 1
        val reached = LEVEL_THRESHOLDS.indexOfLast { totalPoints >= it }
        return reached + 1
    }

    fun pointsForLevel(level: Int): Int {
        val index = (level - 1).coerceIn(0, LEVEL_THRESHOLDS.lastIndex)
        return LEVEL_THRESHOLDS[index]
    }

    fun isMaxLevel(level: Int): Boolean = level >= MAX_LEVEL

    fun calculatePointsToNextLevel(totalPoints: Int): Int {
        val points = totalPoints.coerceAtLeast(0)
        val level = calculateLevel(points)
        if (isMaxLevel(level)) return 0
        return (pointsForLevel(level + 1) - points).coerceAtLeast(0)
    }

    fun calculateProgressToNextLevel(totalPoints: Int): Float {
        val level = calculateLevel(totalPoints)
        if (isMaxLevel(level)) return 1f
        val start = pointsForLevel(level)
        val range = pointsForLevel(level + 1) - start
        if (range <= 0) return 1f
        return ((totalPoints - start).toFloat() / range.toFloat()).coerceIn(0f, 1f)
    }
}
