package com.yumedev.seijakulistkmp.features.search.data.repository

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.features.search.domain.model.RecentSearch
import com.yumedev.seijakulistkmp.features.search.domain.model.SearchScope
import com.yumedev.seijakulistkmp.features.search.domain.repository.RecentSearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RecentSearchRepositoryImpl(
    private val settings: Settings,
    private val json: Json
) : RecentSearchRepository {

    private val _recentSearches = MutableStateFlow<List<RecentSearch>>(emptyList())
    override val recentSearches: StateFlow<List<RecentSearch>> = _recentSearches.asStateFlow()

    init {
        loadRecentSearches()
    }

    private fun loadRecentSearches() {
        val savedSearches = settings.getStringOrNull(KEY_RECENT_SEARCHES) ?: return
        _recentSearches.value = try {
            json.decodeFromString<List<RecentSearchData>>(savedSearches).map { it.toRecentSearch() }
        } catch (e: Exception) {
            settings.remove(KEY_RECENT_SEARCHES)
            emptyList()
        }
    }

    override fun addRecentSearch(query: String, scope: SearchScope, timestamp: Long) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return

        val updatedSearches = buildList {
            add(RecentSearch(id = timestamp, query = trimmed, scope = scope, timestamp = timestamp))
            addAll(
                _recentSearches.value.filterNot {
                    it.scope == scope && it.query.equals(trimmed, ignoreCase = true)
                }
            )
        }.take(MAX_RECENT_SEARCHES)

        _recentSearches.value = updatedSearches
        saveRecentSearches(updatedSearches)
    }

    override fun removeRecentSearch(searchId: Long) {
        val updatedSearches = _recentSearches.value.filter { it.id != searchId }
        _recentSearches.value = updatedSearches
        saveRecentSearches(updatedSearches)
    }

    override fun clearAllRecentSearches() {
        _recentSearches.value = emptyList()
        settings.remove(KEY_RECENT_SEARCHES)
    }

    private fun saveRecentSearches(searches: List<RecentSearch>) {
        val data = searches.map { RecentSearchData.fromRecentSearch(it) }
        settings.putString(KEY_RECENT_SEARCHES, json.encodeToString(data))
    }

    private companion object {
        const val KEY_RECENT_SEARCHES = "recent_searches"
        const val MAX_RECENT_SEARCHES = 10
    }
}

@Serializable
private data class RecentSearchData(
    val id: Long,
    val query: String,
    val searchType: String,
    val timestamp: Long
) {
    fun toRecentSearch(): RecentSearch = RecentSearch(
        id = id,
        query = query,
        scope = SearchScope.entries.firstOrNull { it.name == searchType } ?: SearchScope.ANIME,
        timestamp = timestamp
    )

    companion object {
        fun fromRecentSearch(search: RecentSearch): RecentSearchData = RecentSearchData(
            id = search.id,
            query = search.query,
            searchType = search.scope.name,
            timestamp = search.timestamp
        )
    }
}
