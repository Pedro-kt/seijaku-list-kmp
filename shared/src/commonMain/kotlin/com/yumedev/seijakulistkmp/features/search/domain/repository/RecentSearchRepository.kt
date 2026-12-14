package com.yumedev.seijakulistkmp.features.search.domain.repository

import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import kotlinx.coroutines.flow.StateFlow

interface RecentSearchRepository {
    val recentSearches: StateFlow<List<RecentSearch>>
    fun addRecentSearch(query: String, scope: SearchScope, timestamp: Long)
    fun removeRecentSearch(searchId: Long)
    fun clearAllRecentSearches()
}
