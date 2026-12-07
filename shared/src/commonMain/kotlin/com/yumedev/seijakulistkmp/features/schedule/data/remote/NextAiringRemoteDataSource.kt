package com.yumedev.seijakulistkmp.features.schedule.data.remote

import com.yumedev.seijakulistkmp.features.tracking.data.remote.RemoteNextAiring

interface NextAiringRemoteDataSource {
    suspend fun findNextAiring(ids: List<Int>): List<RemoteNextAiring>
}
