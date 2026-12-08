package com.yumedev.seijakulistkmp.di

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.api.NormalizedCacheFactory
import com.apollographql.apollo.cache.normalized.doNotStore
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.normalizedCache

private const val MEMORY_CACHE_BYTES = 10 * 1024 * 1024

const val APOLLO_CACHE_NAME = "apollo_cache.db"

fun ApolloClient.Builder.withOptInNormalizedCache(
    persistentFactory: NormalizedCacheFactory? = null
): ApolloClient.Builder {
    val memoryFactory = MemoryCacheFactory(maxSizeBytes = MEMORY_CACHE_BYTES)
    val factory = persistentFactory?.let { memoryFactory.chain(it) } ?: memoryFactory
    return normalizedCache(factory)
        .fetchPolicy(FetchPolicy.NetworkOnly)
        .doNotStore(true)
}
