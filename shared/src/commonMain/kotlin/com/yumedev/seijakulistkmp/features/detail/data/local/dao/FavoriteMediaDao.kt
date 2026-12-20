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

    @Query("SELECT * FROM favorite_media WHERE media_id = :mediaId AND media_type = :mediaType LIMIT 1")
    suspend fun get(mediaId: Int, mediaType: String): FavoriteMediaEntity?

    @Query("SELECT * FROM favorite_media WHERE media_type = :mediaType ORDER BY added_at DESC")
    fun observeAll(mediaType: String): Flow<List<FavoriteMediaEntity>>

    @Query("SELECT * FROM favorite_media")
    suspend fun getAll(): List<FavoriteMediaEntity>

    @Query("SELECT * FROM favorite_media WHERE synced_at IS NULL")
    suspend fun getUnsynced(): List<FavoriteMediaEntity>

    @Query("SELECT COUNT(*) FROM favorite_media WHERE synced_at IS NULL")
    suspend fun countUnsynced(): Int

    @Query("UPDATE favorite_media SET synced_at = :syncedAt WHERE media_id = :mediaId AND media_type = :mediaType AND added_at = :addedAt")
    suspend fun markSynced(mediaId: Int, mediaType: String, addedAt: Long, syncedAt: Long)

    @Query("SELECT * FROM favorite_media WHERE title IS NULL")
    suspend fun getMissingMetadata(): List<FavoriteMediaEntity>

    @Query("UPDATE favorite_media SET title = :title, cover_image_url = :coverImageUrl, synced_at = NULL WHERE media_id = :mediaId AND media_type = :mediaType")
    suspend fun updateMetadata(mediaId: Int, mediaType: String, title: String, coverImageUrl: String?)
}
