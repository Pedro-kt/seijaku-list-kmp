package com.yumedev.seijakulistkmp.features.schedule.domain.model

enum class CountdownUnit {
    MINUTES,
    HOURS,
    DAYS
}

data class NextAiringCountdown(
    val value: Int,
    val unit: CountdownUnit
) {
    companion object {
        private const val MINUTE_SECONDS = 60L
        private const val HOUR_SECONDS = 60 * MINUTE_SECONDS
        private const val DAY_SECONDS = 24 * HOUR_SECONDS

        fun of(airingAt: Long, now: Long): NextAiringCountdown? {
            val remaining = airingAt - now
            if (remaining <= 0) return null
            return when {
                remaining < HOUR_SECONDS -> NextAiringCountdown(
                    value = (remaining / MINUTE_SECONDS).coerceAtLeast(1).toInt(),
                    unit = CountdownUnit.MINUTES
                )
                remaining < DAY_SECONDS -> NextAiringCountdown(
                    value = (remaining / HOUR_SECONDS).toInt(),
                    unit = CountdownUnit.HOURS
                )
                else -> NextAiringCountdown(
                    value = (remaining / DAY_SECONDS).toInt(),
                    unit = CountdownUnit.DAYS
                )
            }
        }
    }
}
