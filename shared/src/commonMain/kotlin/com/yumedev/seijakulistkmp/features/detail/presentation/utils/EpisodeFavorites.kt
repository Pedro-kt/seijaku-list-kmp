package com.yumedev.seijakulistkmp.features.detail.presentation.utils

import com.yumedev.seijakulistkmp.features.detail.domain.model.FavoriteEpisode

object EpisodeFavorites {

    fun key(number: Int?, index: Int): Int = number ?: (index + 1)

    fun matches(favorite: FavoriteEpisode, key: Int, title: String?): Boolean {
        val episodeTitle = title?.trim().orEmpty()
        val favoriteTitle = favorite.episodeTitle.trim()
        return if (episodeTitle.isNotEmpty() && favoriteTitle.isNotEmpty()) {
            favoriteTitle == episodeTitle
        } else {
            favorite.episodeNumber == key
        }
    }

    fun find(favorites: List<FavoriteEpisode>, key: Int, title: String?): FavoriteEpisode? =
        favorites.firstOrNull { matches(it, key, title) }
}
