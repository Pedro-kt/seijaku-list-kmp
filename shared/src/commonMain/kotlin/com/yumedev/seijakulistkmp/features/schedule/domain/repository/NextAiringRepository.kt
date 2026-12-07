package com.yumedev.seijakulistkmp.features.schedule.domain.repository

import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import kotlinx.coroutines.flow.Flow

interface NextAiringRepository {
    fun observeNextAiring(): Flow<Map<Int, NextAiring>>

    suspend fun refresh(mediaIds: Set<Int>, force: Boolean): Result<Unit>
}
