package com.yumedev.seijakulistkmp.features.detail.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteEpisodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteEpisodeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favoriteEpisode: FavoriteEpisodeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favoriteEpisodes: List<FavoriteEpisodeEntity>)

    @Delete
    suspend fun delete(favoriteEpisode: FavoriteEpisodeEntity)

    @Query("DELETE FROM favorite_episodes WHERE user_id = :userId AND media_id = :mediaId AND episode_number = :episodeNumber")
    suspend fun deleteByEpisode(userId: String, mediaId: Int, episodeNumber: Int)

    @Query("SELECT * FROM favorite_episodes WHERE user_id = :userId AND media_id = :mediaId")
    fun observeFavoritesByMedia(userId: String, mediaId: Int): Flow<List<FavoriteEpisodeEntity>>

    @Query("SELECT * FROM favorite_episodes WHERE user_id = :userId AND media_id = :mediaId")
    suspend fun getFavoritesByMedia(userId: String, mediaId: Int): List<FavoriteEpisodeEntity>

    @Query("SELECT * FROM favorite_episodes WHERE user_id = :userId")
    suspend fun getAllByUser(userId: String): List<FavoriteEpisodeEntity>

    @Query("SELECT * FROM favorite_episodes WHERE user_id = :userId")
    fun observeAllByUser(userId: String): Flow<List<FavoriteEpisodeEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_episodes WHERE user_id = :userId AND media_id = :mediaId AND episode_number = :episodeNumber LIMIT 1)")
    suspend fun isFavorite(userId: String, mediaId: Int, episodeNumber: Int): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_episodes WHERE user_id = :userId AND media_id = :mediaId AND episode_number = :episodeNumber LIMIT 1)")
    fun observeIsFavorite(userId: String, mediaId: Int, episodeNumber: Int): Flow<Boolean>

    @Query("DELETE FROM favorite_episodes WHERE user_id = :userId")
    suspend fun deleteAllByUser(userId: String)

    @Query("UPDATE favorite_episodes SET rating = :rating, comment = :comment, synced_at = NULL WHERE id = :id")
    suspend fun updateRatingAndComment(id: Long, rating: Int?, comment: String?)

    @Query("SELECT * FROM favorite_episodes WHERE user_id = :userId AND synced_at IS NULL")
    suspend fun getUnsyncedByUser(userId: String): List<FavoriteEpisodeEntity>

    @Query("UPDATE favorite_episodes SET synced_at = :syncedAt WHERE id = :id")
    suspend fun markSynced(id: Long, syncedAt: Long)

    @Query("DELETE FROM favorite_episodes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM favorite_episodes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FavoriteEpisodeEntity?

    @Query("SELECT * FROM favorite_episodes WHERE user_id != :excludeUserId")
    suspend fun getAllExceptUser(excludeUserId: String): List<FavoriteEpisodeEntity>

    @Query("UPDATE favorite_episodes SET user_id = :newUserId WHERE user_id != :newUserId")
    suspend fun migrateAllEpisodesToUser(newUserId: String)

    @Query("SELECT COUNT(*) FROM favorite_episodes")
    fun observeTableChanges(): Flow<Int>
}
