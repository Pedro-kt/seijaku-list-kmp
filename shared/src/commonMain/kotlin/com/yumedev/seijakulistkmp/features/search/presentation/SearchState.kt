package com.yumedev.seijakulistkmp.features.search.presentation

import androidx.compose.runtime.Immutable
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchFilters
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.usecase.ListKey
import com.yumedev.seijakulistkmp.features.search.presentation.model.TrendingUiState
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus

@Immutable
data class SearchState(
    val isExpanded: Boolean = false,
    val query: String = "",
    val scope: SearchScope = SearchScope.ALL,
    val filters: SearchFilters = SearchFilters(),
    val browseMediaType: MediaType = MediaType.ANIME,
    val recentSearches: List<RecentSearch> = emptyList(),
    val trending: TrendingUiState = TrendingUiState.Loading,
    val listStatuses: Map<ListKey, MediaListStatus> = emptyMap()
)
