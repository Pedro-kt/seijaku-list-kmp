package com.yumedev.seijakulistkmp.features.achievements.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAchievementDao {

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId")
    fun getUserAchievements(userId: String): Flow<List<UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1")
    fun getUnlockedAchievements(userId: String): Flow<List<UserAchievementEntity>>

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND achievement_id = :achievementId")
    suspend fun getUserAchievement(userId: String, achievementId: String): UserAchievementEntity?

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId")
    suspend fun getAllByUser(userId: String): List<UserAchievementEntity>

    @Query("SELECT * FROM user_achievements WHERE user_id != :userId")
    suspend fun getAllExceptUser(userId: String): List<UserAchievementEntity>

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND needs_sync = 1")
    suspend fun getAchievementsNeedingSync(userId: String): List<UserAchievementEntity>

    @Query("DELETE FROM user_achievements WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAchievement(achievement: UserAchievementEntity): Long

    @Update
    suspend fun updateUserAchievement(achievement: UserAchievementEntity)

    @Query("UPDATE user_achievements SET is_synced = 1, needs_sync = 0 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1")
    fun getUnlockedCount(userId: String): Flow<Int>

    @Query("""
        SELECT SUM(
            CASE
                WHEN a.tier = 'BRONZE' THEN 10
                WHEN a.tier = 'SILVER' THEN 25
                WHEN a.tier = 'GOLD' THEN 50
                WHEN a.tier = 'PLATINUM' THEN 100
                WHEN a.tier = 'DIAMOND' THEN 250
                ELSE 0
            END
        )
        FROM user_achievements ua
        JOIN achievements a ON ua.achievement_id = a.id
        WHERE ua.user_id = :userId AND ua.is_unlocked = 1
    """)
    suspend fun getTotalPoints(userId: String): Int?
}
