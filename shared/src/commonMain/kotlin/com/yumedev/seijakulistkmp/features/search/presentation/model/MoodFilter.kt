package com.yumedev.seijakulistkmp.features.search.presentation.model

import androidx.compose.ui.graphics.vector.ImageVector
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchRequest
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.*
import org.jetbrains.compose.resources.StringResource
import seijakulistkmp.shared.generated.resources.*

enum class MoodFilter(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val icon: ImageVector,
    val genres: List<String>,
    val tags: List<String> = emptyList(),
    val minEpisodes: Int? = null
) {
    CRY(
        titleRes = Res.string.mood_cry_title,
        descriptionRes = Res.string.mood_cry_description,
        icon = TablerIcons.Outlined.CloudRain,
        genres = listOf("Drama", "Romance")
    ),
    ADRENALINE(
        titleRes = Res.string.mood_adrenaline_title,
        descriptionRes = Res.string.mood_adrenaline_description,
        icon = TablerIcons.Outlined.Bolt,
        genres = listOf("Action", "Sports", "Adventure")
    ),
    CALM(
        titleRes = Res.string.mood_calm_title,
        descriptionRes = Res.string.mood_calm_description,
        icon = TablerIcons.Outlined.Plant,
        genres = listOf(),
        tags = listOf("Iyashikei")
    ),
    LAUGH(
        titleRes = Res.string.mood_laugh_title,
        descriptionRes = Res.string.mood_laugh_description,
        icon = TablerIcons.Outlined.MoodHappy,
        genres = listOf("Comedy", "Slice of Life")
    ),
    MIND_BREAKING(
        titleRes = Res.string.mood_mind_breaking_title,
        descriptionRes = Res.string.mood_mind_breaking_description,
        icon = TablerIcons.Outlined.Bulb,
        genres = listOf("Psychological", "Mystery", "Thriller")
    ),
    MARATHON(
        titleRes = Res.string.mood_marathon_title,
        descriptionRes = Res.string.mood_marathon_description,
        icon = TablerIcons.Outlined.Infinity,
        genres = listOf(),
        minEpisodes = 75
    );

    val isAnimeOnly: Boolean
        get() = minEpisodes != null

    fun toRequest(mediaType: MediaType): SearchRequest = if (minEpisodes != null) {
        SearchRequest.MinEpisodes(minEpisodes)
    } else {
        SearchRequest.Genres(genres = genres, tags = tags, mediaType = mediaType)
    }

    companion object {
        fun available(mediaType: MediaType): List<MoodFilter> =
            entries.filter { mediaType == MediaType.ANIME || !it.isAnimeOnly }
    }
}
