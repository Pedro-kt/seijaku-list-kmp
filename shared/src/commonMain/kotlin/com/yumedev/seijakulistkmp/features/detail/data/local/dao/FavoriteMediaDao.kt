package com.yumedev.seijakulistkmp.features.detail.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMediaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteMediaEntity)

    @Query("DELETE FROM favorite_media WHERE media_id = :mediaId AND media_type = :mediaType")
    suspend fun delete(mediaId: Int, mediaType: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_media WHERE media_id = :mediaId AND media_type = :mediaType LIMIT 1)")
    fun observeIsFavorite(mediaId: Int, mediaType: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_media WHERE media_id = :mediaId AND media_type = :mediaType LIMIT 1)")
    suspend fun isFavorite(mediaId: Int, mediaType: String): Boolean
}
