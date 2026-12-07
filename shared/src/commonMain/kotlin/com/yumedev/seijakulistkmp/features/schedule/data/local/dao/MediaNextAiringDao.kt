package com.yumedev.seijakulistkmp.features.schedule.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.MediaNextAiringEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaNextAiringDao {

    @Query("SELECT * FROM media_next_airing")
    fun observeAll(): Flow<List<MediaNextAiringEntity>>

    @Query("SELECT * FROM media_next_airing")
    suspend fun getAll(): List<MediaNextAiringEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<MediaNextAiringEntity>)

    @Query("DELETE FROM media_next_airing WHERE media_id NOT IN (:mediaIds)")
    suspend fun deleteNotIn(mediaIds: List<Int>)

    @Query("DELETE FROM media_next_airing")
    suspend fun deleteAll()
}
