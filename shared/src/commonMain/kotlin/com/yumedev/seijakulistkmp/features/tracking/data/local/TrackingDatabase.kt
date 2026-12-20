package com.yumedev.seijakulistkmp.features.tracking.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.yumedev.seijakulistkmp.features.schedule.data.local.dao.MediaNextAiringDao
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.MediaNextAiringEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementCategoryDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.AchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserAchievementDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.dao.UserLevelDao
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementCategoryEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.AchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserAchievementEntity
import com.yumedev.seijakulistkmp.features.achievements.data.local.entities.UserLevelEntity
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteEpisodeDao
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.FavoriteMediaDao
import com.yumedev.seijakulistkmp.features.detail.data.local.dao.MediaDetailCacheDao
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteEpisodeEntity
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.FavoriteMediaEntity
import com.yumedev.seijakulistkmp.features.detail.data.local.entity.MediaDetailCacheEntity
import com.yumedev.seijakulistkmp.features.profile.data.local.dao.UserProfileDao
import com.yumedev.seijakulistkmp.features.profile.data.local.entity.UserProfileEntity
import com.yumedev.seijakulistkmp.features.schedule.data.local.dao.AiringScheduleDao
import com.yumedev.seijakulistkmp.features.schedule.data.local.entity.AiringScheduleEntity
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import com.yumedev.seijakulistkmp.features.tracking.data.local.entity.MediaListEntryEntity

@Database(
    entities = [
        MediaListEntryEntity::class,
        UserProfileEntity::class,
        AiringScheduleEntity::class,
        FavoriteEpisodeEntity::class,
        AchievementEntity::class,
        AchievementCategoryEntity::class,
        UserAchievementEntity::class,
        UserLevelEntity::class,
        MediaNextAiringEntity::class,
        MediaDetailCacheEntity::class,
        FavoriteMediaEntity::class,
    ],
    version = 18,
    exportSchema = true
)
abstract class TrackingDatabase : RoomDatabase() {
    abstract fun mediaListDao(): MediaListDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun airingScheduleDao(): AiringScheduleDao
    abstract fun favoriteEpisodeDao(): FavoriteEpisodeDao
    abstract fun achievementDao(): AchievementDao
    abstract fun achievementCategoryDao(): AchievementCategoryDao
    abstract fun userAchievementDao(): UserAchievementDao
    abstract fun userLevelDao(): UserLevelDao
    abstract fun mediaNextAiringDao(): MediaNextAiringDao
    abstract fun mediaDetailCacheDao(): MediaDetailCacheDao
    abstract fun favoriteMediaDao(): FavoriteMediaDao

    companion object {
        const val DATABASE_NAME = "seijaku_tracking.db"
    }
}

expect object TrackingDatabaseBuilder {
    fun create(): RoomDatabase.Builder<TrackingDatabase>
}
