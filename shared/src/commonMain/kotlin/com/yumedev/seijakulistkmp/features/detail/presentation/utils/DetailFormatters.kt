package com.yumedev.seijakulistkmp.features.detail.presentation.utils

import androidx.compose.ui.graphics.Color

object DetailFormatters {

    private const val METADATA_SEPARATOR = " · "

    fun formatScore(score: Double): String {
        val formatted = (score / 10.0 * 100).toInt() / 100.0
        return formatted.toString().take(4).trimEnd('.')
    }

    fun formatVotes(votes: Int?, votesLabel: String): String {
        votes ?: return ""
        return when {
            votes >= 1_000_000 -> {
                val m = (votes / 100_000.0).toInt() / 10.0
                "${m}M $votesLabel"
            }
            votes >= 1_000 -> {
                val k = (votes / 100.0).toInt() / 10.0
                "${k}K $votesLabel"
            }
            else -> "$votes $votesLabel"
        }
    }

    fun joinMetadata(parts: List<String?>, separator: String = METADATA_SEPARATOR): String =
        parts.mapNotNull { it?.trim()?.takeIf { part -> part.isNotEmpty() } }.joinToString(separator)

    fun secondsUntil(airingAt: Long, nowSeconds: Long): Long = airingAt - nowSeconds

    fun formatCountdown(
        secondsLeft: Long,
        daysLabel: String,
        hoursLabel: String,
        minutesLabel: String
    ): String {
        val totalMinutes = ((secondsLeft + 59) / 60).coerceAtLeast(1)
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes / 60) % 24
        val minutes = totalMinutes % 60
        return when {
            days > 0 -> joinMetadata(listOf("$days$daysLabel", hours.takeIf { it > 0 }?.let { "$it$hoursLabel" }), " ")
            hours > 0 -> joinMetadata(listOf("$hours$hoursLabel", minutes.takeIf { it > 0 }?.let { "$it$minutesLabel" }), " ")
            else -> "$minutes$minutesLabel"
        }
    }

    fun parseHexColor(colorString: String, defaultColor: Color): Color {
        return try {
            val hex = colorString.removePrefix("#")
            val colorInt = hex.toLongOrNull(16) ?: return defaultColor
            Color(colorInt or 0xFF000000)
        } catch (e: Exception) {
            defaultColor
        }
    }

    fun getContrastingTextColor(backgroundColor: Color): Color {
        val red = backgroundColor.red
        val green = backgroundColor.green
        val blue = backgroundColor.blue

        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue)

        return if (luminance > 0.5) {
            Color.Black
        } else {
            Color.White
        }
    }
}
