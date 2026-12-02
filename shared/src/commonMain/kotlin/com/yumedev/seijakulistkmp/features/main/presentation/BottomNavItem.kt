package com.yumedev.seijakulistkmp.features.main.presentation

import org.jetbrains.compose.resources.StringResource
import seijakulistkmp.shared.generated.resources.Res
import seijakulistkmp.shared.generated.resources.nav_anime
import seijakulistkmp.shared.generated.resources.nav_home
import seijakulistkmp.shared.generated.resources.nav_manga
import seijakulistkmp.shared.generated.resources.nav_profile
import seijakulistkmp.shared.generated.resources.nav_search

sealed class BottomNavItem(
    val route: String,
    val titleRes: StringResource,
    val index: Int
) {

    data object Anime : BottomNavItem(
        route = "anime",
        titleRes = Res.string.nav_anime,
        index = 0
    )

    data object Manga : BottomNavItem(
        route = "manga",
        titleRes = Res.string.nav_manga,
        index = 1
    )

    data object Home : BottomNavItem(
        route = "home",
        titleRes = Res.string.nav_home,
        index = 2
    )

    data object Search : BottomNavItem(
        route = "search",
        titleRes = Res.string.nav_search,
        index = 3
    )

    data object Profile : BottomNavItem(
        route = "profile",
        titleRes = Res.string.nav_profile,
        index = 4
    )

    companion object {
        val items: List<BottomNavItem> by lazy { listOf(Anime, Manga, Home, Search, Profile) }

        fun fromIndex(index: Int): BottomNavItem = when (index) {
            0 -> Anime
            1 -> Manga
            3 -> Search
            4 -> Profile
            else -> Home
        }
    }
}
