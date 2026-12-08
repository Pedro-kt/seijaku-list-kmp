package com.yumedev.seijakulistkmp.features.achievements.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLevelDao {

    @Query("SELECT * FROM user_level WHERE user_id = :userId")
    fun getUserLevel(userId: String): Flow<UserLevelEntity?>

    @Query("SELECT * FROM user_level WHERE user_id = :userId")
    suspend fun getUserLevelSync(userId: String): UserLevelEntity?

    @Upsert
    suspend fun upsert(level: UserLevelEntity)

    @Query("DELETE FROM user_level WHERE user_id = :userId")
    suspend fun deleteForUser(userId: String)
}
