package com.yumedev.seijakulistkmp.features.detail.data.mapper

import com.yumedev.seijakulistkmp.features.detail.domain.model.Episode

object EpisodeNumberParser {

    private val episodePrefix = Regex(
        "^\\s*(?:episode|episodio|ep\\.?|#)\\s*(\\d+)\\b",
        RegexOption.IGNORE_CASE
    )

    fun parse(title: String?): Int? {
        if (title.isNullOrBlank()) return null
        return episodePrefix.find(title)?.groupValues?.get(1)?.toIntOrNull()
    }

    fun order(episodes: List<Episode>): List<Episode> {
        if (episodes.isEmpty()) return episodes
        val allNumbered = episodes.all { it.number != null }
        if (!allNumbered) return episodes
        return episodes.sortedBy { it.number }
    }
}
