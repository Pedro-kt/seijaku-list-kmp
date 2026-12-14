package com.yumedev.seijakulistkmp.features.detail.data.remote

import com.apollographql.apollo.ApolloClient
import com.yumedev.seijakulistkmp.data.remote.graphql.GetAnimeDetailQuery
import com.yumedev.seijakulistkmp.data.remote.graphql.GetMangaDetailQuery
import com.yumedev.seijakulistkmp.features.detail.data.mapper.toMediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaDetail
import com.yumedev.seijakulistkmp.features.detail.domain.model.MediaType

interface MediaDetailRemoteDataSource {
    suspend fun fetch(id: Int, type: MediaType): MediaDetail
}

class ApolloMediaDetailRemoteDataSource(
    private val apolloClient: ApolloClient
) : MediaDetailRemoteDataSource {

    override suspend fun fetch(id: Int, type: MediaType): MediaDetail = when (type) {
        MediaType.ANIME -> {
            val response = apolloClient.query(GetAnimeDetailQuery(id = id)).execute()
            response.exception?.let { throw it }
            if (response.hasErrors()) throw MediaDetailRemoteException(response.errors?.firstOrNull()?.message)
            response.data?.Media?.toMediaDetail() ?: throw MediaDetailRemoteException(null)
        }
        MediaType.MANGA -> {
            val response = apolloClient.query(GetMangaDetailQuery(id = id)).execute()
            response.exception?.let { throw it }
            if (response.hasErrors()) throw MediaDetailRemoteException(response.errors?.firstOrNull()?.message)
            response.data?.Media?.toMediaDetail() ?: throw MediaDetailRemoteException(null)
        }
    }
}

class MediaDetailRemoteException(message: String?) : Exception(message ?: "Media not found")
