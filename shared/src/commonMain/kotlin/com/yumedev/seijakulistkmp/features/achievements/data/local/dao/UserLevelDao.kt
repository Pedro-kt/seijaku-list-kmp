package com.yumedev.seijakulistkmp.features.achievements.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLevelDao {

    @Query("SELECT * FROM user_level WHERE user_id = :userId")
    fun getUserLevel(userId: String): Flow<UserLevelEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserLevel(level: UserLevelEntity)

    @Update
    suspend fun updateUserLevel(level: UserLevelEntity)
}
