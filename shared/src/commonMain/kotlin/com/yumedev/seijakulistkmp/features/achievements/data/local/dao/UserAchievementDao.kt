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

    @Query("SELECT * FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1 AND needs_sync = 1")
    suspend fun getPendingUpload(userId: String): List<UserAchievementEntity>

    @Query("SELECT COUNT(*) FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1 AND needs_sync = 1")
    suspend fun countPendingUpload(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(achievements: List<UserAchievementEntity>)

    @Update
    suspend fun updateUserAchievement(achievement: UserAchievementEntity)

    @Update
    suspend fun updateAll(achievements: List<UserAchievementEntity>)

    @Query(
        """
        UPDATE user_achievements
        SET is_unlocked = 1,
            unlocked_at = :unlockedAt,
            current_value = :targetValue,
            target_value = :targetValue,
            last_checked_at = :now,
            updated_at = :now,
            needs_sync = 1,
            is_synced = 0
        WHERE user_id = :userId AND achievement_id = :achievementId AND is_unlocked = 0
        """
    )
    suspend fun markUnlocked(
        userId: String,
        achievementId: String,
        targetValue: Int,
        unlockedAt: Long,
        now: Long
    ): Int

    @Query(
        """
        UPDATE user_achievements
        SET is_unlocked = 1,
            unlocked_at = :unlockedAt,
            current_value = target_value,
            last_checked_at = :now,
            updated_at = :now,
            needs_sync = 0,
            is_synced = 1
        WHERE user_id = :userId AND achievement_id = :achievementId AND is_unlocked = 0
        """
    )
    suspend fun applyRemoteUnlock(userId: String, achievementId: String, unlockedAt: Long, now: Long): Int

    @Query(
        """
        UPDATE user_achievements
        SET unlocked_at = :unlockedAt
        WHERE user_id = :userId AND achievement_id = :achievementId AND is_unlocked = 1
            AND (unlocked_at IS NULL OR unlocked_at > :unlockedAt)
        """
    )
    suspend fun keepEarliestUnlock(userId: String, achievementId: String, unlockedAt: Long): Int

    @Query("UPDATE user_achievements SET is_synced = 1, needs_sync = 0 WHERE id IN (:ids)")
    suspend fun markUploaded(ids: List<Long>)

    @Query("UPDATE user_achievements SET needs_sync = 1, is_synced = 0 WHERE user_id = :userId AND achievement_id = :achievementId")
    suspend fun markNeedsUpload(userId: String, achievementId: String)

    @Query("DELETE FROM user_achievements WHERE user_id = :userId")
    suspend fun deleteAllForUser(userId: String)

    @Query("SELECT COUNT(*) FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1")
    fun getUnlockedCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_achievements WHERE user_id = :userId AND is_unlocked = 1")
    suspend fun countUnlocked(userId: String): Int

    @Query(
        """
        SELECT COALESCE(SUM(a.points), 0)
        FROM user_achievements ua
        JOIN achievements a ON ua.achievement_id = a.id
        WHERE ua.user_id = :userId AND ua.is_unlocked = 1
        """
    )
    suspend fun sumUnlockedPoints(userId: String): Int
}
