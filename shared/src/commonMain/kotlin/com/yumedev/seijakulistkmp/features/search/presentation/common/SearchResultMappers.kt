package com.yumedev.seijakulistkmp.features.search.presentation.common

import com.yumedev.seijakulistkmp.core.util.MediaStringFormatter
import com.yumedev.seijakulistkmp.features.search.domain.model.CharacterSearchResult
import com.yumedev.seijakulistkmp.features.search.domain.model.MediaSearchResult
import com.yumedev.seijakulistkmp.features.search.presentation.model.CharacterAppearanceUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.CharacterResultUi
import com.yumedev.seijakulistkmp.features.search.presentation.model.MediaResultUi

suspend fun MediaSearchResult.toUi(formatter: MediaStringFormatter): MediaResultUi = MediaResultUi(
    id = id,
    idMal = idMal,
    mediaType = mediaType,
    title = title.ifBlank { formatter.getUnknownString() },
    nativeTitle = nativeTitle?.takeIf { it != title },
    coverUrl = coverUrl,
    score = averageScore?.div(10.0),
    year = year,
    formatLabel = formatter.formatMediaFormat(format) ?: format,
    status = status,
    episodes = episodes,
    chapters = chapters,
    volumes = volumes,
    genres = genres
)

fun CharacterSearchResult.toUi(): CharacterResultUi = CharacterResultUi(
    id = id,
    name = name,
    nativeName = nativeName?.takeIf { it != name },
    imageUrl = imageUrl,
    appearances = appearances.map {
        CharacterAppearanceUi(
            mediaId = it.mediaId,
            title = it.title,
            mediaType = it.mediaType,
            role = it.role
        )
    }
)

object PagedMerge {
    fun <T, K> merge(current: List<T>, newItems: List<T>, key: (T) -> K): List<T> {
        val seen = current.mapTo(HashSet()) { key(it) }
        return current + newItems.filter { seen.add(key(it)) }
    }
}
