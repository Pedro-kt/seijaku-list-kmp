package com.yumedev.seijakulistkmp.features.achievements.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY `order` ASC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE category_id = :categoryId ORDER BY `order` ASC")
    fun getAchievementsByCategory(categoryId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE id = :id")
    suspend fun getAchievementById(id: String): AchievementEntity?

    @Upsert
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun getAchievementsCount(): Int

    @Query("SELECT * FROM achievements ORDER BY `order` ASC")
    suspend fun getAllSync(): List<AchievementEntity>

    @Query("DELETE FROM achievements WHERE id NOT IN (:ids)")
    suspend fun deleteNotIn(ids: List<String>)
}
