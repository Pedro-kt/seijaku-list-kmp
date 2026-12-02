package com.yumedev.seijakulistkmp.features.achievements.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementCategoryDao {

    @Query("SELECT * FROM achievement_categories ORDER BY `order` ASC")
    fun getAllCategories(): Flow<List<AchievementCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<AchievementCategoryEntity>)
}
