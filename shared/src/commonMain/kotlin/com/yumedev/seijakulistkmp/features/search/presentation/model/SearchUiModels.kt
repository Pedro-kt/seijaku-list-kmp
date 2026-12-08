package com.yumedev.seijakulistkmp.features.search.presentation.model

import androidx.compose.runtime.Immutable
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.error.ErrorType
import com.yumedev.seijakulistkmp.features.search.domain.model.TrendingMedia

@Immutable
data class MediaResultUi(
    val id: Int,
    val idMal: Int?,
    val mediaType: MediaType,
    val title: String,
    val nativeTitle: String?,
    val coverUrl: String,
    val score: Double?,
    val year: Int?,
    val formatLabel: String?,
    val status: String?,
    val episodes: Int?,
    val chapters: Int?,
    val volumes: Int?,
    val genres: List<String>
)

@Immutable
data class CharacterAppearanceUi(
    val mediaId: Int,
    val title: String,
    val mediaType: MediaType?,
    val role: String?
)

@Immutable
data class CharacterResultUi(
    val id: Int,
    val name: String,
    val nativeName: String?,
    val imageUrl: String,
    val appearances: List<CharacterAppearanceUi>
)

@Immutable
sealed interface ResultsUiState {
    data object Idle : ResultsUiState
    data object Loading : ResultsUiState
    data object Empty : ResultsUiState
    data class Error(val errorType: ErrorType) : ResultsUiState

    data class Sections(
        val anime: List<MediaResultUi>,
        val manga: List<MediaResultUi>,
        val characters: List<CharacterResultUi>,
        val hasMoreAnime: Boolean,
        val hasMoreManga: Boolean,
        val hasMoreCharacters: Boolean,
        val fromCache: Boolean
    ) : ResultsUiState

    data class Paged(
        val media: List<MediaResultUi> = emptyList(),
        val characters: List<CharacterResultUi> = emptyList(),
        val nextPage: Int = 2,
        val hasNextPage: Boolean = false,
        val isLoadingMore: Boolean = false,
        val loadMoreError: ErrorType? = null,
        val fromCache: Boolean = false
    ) : ResultsUiState {
        val itemCount: Int
            get() = media.size + characters.size
    }
}

@Immutable
sealed interface TrendingUiState {
    data object Loading : TrendingUiState
    data class Error(val errorType: ErrorType) : TrendingUiState
    data class Content(val items: List<TrendingMedia>, val fromCache: Boolean) : TrendingUiState
}
