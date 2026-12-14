package com.yumedev.seijakulistkmp.features.detail.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.MediaDetailCacheEntity

@Dao
interface MediaDetailCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MediaDetailCacheEntity)

    @Query("SELECT * FROM media_detail_cache WHERE media_id = :mediaId AND media_type = :mediaType LIMIT 1")
    suspend fun get(mediaId: Int, mediaType: String): MediaDetailCacheEntity?

    @Query("DELETE FROM media_detail_cache WHERE media_id = :mediaId AND media_type = :mediaType")
    suspend fun delete(mediaId: Int, mediaType: String)

    @Query("DELETE FROM media_detail_cache WHERE rowid NOT IN (SELECT rowid FROM media_detail_cache ORDER BY fetched_at DESC LIMIT :keep)")
    suspend fun prune(keep: Int)
}
