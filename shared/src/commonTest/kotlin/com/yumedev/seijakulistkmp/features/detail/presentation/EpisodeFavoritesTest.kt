package com.yumedev.seijakulistkmp.features.detail.presentation

import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteEpisode
import com.yumedev.seijakulistkmp.features.detail.presentation.utils.EpisodeFavorites
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EpisodeFavoritesTest {

    private fun favorite(number: Int, title: String) = FavoriteEpisode(
        userId = "u",
        mediaId = 1,
        episodeNumber = number,
        episodeTitle = title,
        thumbnailUrl = null,
        markedAt = 0L
    )

    @Test
    fun legacyFavoriteStoredByIndexFollowsItsTitle() {
        val legacy = favorite(number = 1, title = "Episode 12 - Finale")
        val favorites = listOf(legacy)

        assertEquals(legacy, EpisodeFavorites.find(favorites, key = 12, title = "Episode 12 - Finale"))
        assertNull(EpisodeFavorites.find(favorites, key = 1, title = "Episode 1 - Start"))
    }

    @Test
    fun fallsBackToNumberWhenTitleIsMissing() {
        val favorites = listOf(favorite(number = 3, title = ""))

        assertEquals(favorites.first(), EpisodeFavorites.find(favorites, key = 3, title = "Episode 3"))
        assertNull(EpisodeFavorites.find(favorites, key = 4, title = null))
    }

    @Test
    fun keyUsesParsedNumberOrPosition() {
        assertEquals(7, EpisodeFavorites.key(number = 7, index = 0))
        assertEquals(3, EpisodeFavorites.key(number = null, index = 2))
    }
}
