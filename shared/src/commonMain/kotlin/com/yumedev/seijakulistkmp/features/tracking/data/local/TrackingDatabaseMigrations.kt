package com.yumedev.seijakulistkmp.features.tracking.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN media_status TEXT DEFAULT NULL")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN favorite_position INTEGER DEFAULT NULL")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_media_list_entries_favorite_position ON media_list_entries(favorite_position)")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS airing_schedules (
                id INTEGER PRIMARY KEY NOT NULL,
                media_id INTEGER NOT NULL,
                media_title_romaji TEXT NOT NULL,
                media_title_english TEXT,
                media_title_native TEXT,
                cover_image_url TEXT,
                cover_image_color TEXT,
                episode INTEGER NOT NULL,
                airing_at INTEGER NOT NULL,
                time_until_airing INTEGER NOT NULL,
                genres TEXT NOT NULL,
                average_score INTEGER,
                format TEXT,
                status TEXT,
                cached_at INTEGER NOT NULL,
                week_start INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_airing_schedules_week_start ON airing_schedules(week_start)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_airing_schedules_airing_at ON airing_schedules(airing_at)")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS favorite_episodes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                user_id TEXT NOT NULL,
                media_id INTEGER NOT NULL,
                episode_number INTEGER NOT NULL,
                episode_title TEXT NOT NULL,
                thumbnail_url TEXT,
                marked_at INTEGER NOT NULL,
                synced_at INTEGER
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_favorite_episodes_user_id ON favorite_episodes(user_id)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_favorite_episodes_media_id ON favorite_episodes(media_id)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_favorite_episodes_user_id_media_id_episode_number ON favorite_episodes(user_id, media_id, episode_number)")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE favorite_episodes ADD COLUMN rating INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE favorite_episodes ADD COLUMN comment TEXT DEFAULT NULL")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE airing_schedules ADD COLUMN total_episodes INTEGER DEFAULT NULL")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE user_profiles ADD COLUMN firstAccessMonth INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE user_profiles ADD COLUMN firstAccessYear INTEGER DEFAULT NULL")
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS achievement_categories (
                id TEXT PRIMARY KEY NOT NULL,
                name_key TEXT NOT NULL,
                icon_name TEXT NOT NULL,
                color TEXT NOT NULL,
                `order` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_achievement_categories_id ON achievement_categories(id)")

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS achievements (
                id TEXT PRIMARY KEY NOT NULL,
                category_id TEXT NOT NULL,
                name_key TEXT NOT NULL,
                description_key TEXT NOT NULL,
                icon_name TEXT NOT NULL,
                tier TEXT NOT NULL,
                points INTEGER NOT NULL,
                is_secret INTEGER NOT NULL,
                is_temporal INTEGER NOT NULL,
                temporal_start_date TEXT,
                temporal_end_date TEXT,
                requirement_json TEXT NOT NULL,
                `order` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_achievements_category_id ON achievements(category_id)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_achievements_tier ON achievements(tier)")

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_level (
                user_id TEXT PRIMARY KEY NOT NULL,
                current_level INTEGER NOT NULL,
                total_points INTEGER NOT NULL,
                achievements_unlocked INTEGER NOT NULL,
                total_achievements INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_user_level_user_id ON user_level(user_id)")

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_achievements (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                user_id TEXT NOT NULL,
                achievement_id TEXT NOT NULL,
                current_value INTEGER NOT NULL,
                target_value INTEGER NOT NULL,
                is_unlocked INTEGER NOT NULL,
                unlocked_at INTEGER,
                last_checked_at INTEGER NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                is_synced INTEGER NOT NULL,
                needs_sync INTEGER NOT NULL,
                FOREIGN KEY(achievement_id) REFERENCES achievements(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_user_achievements_user_id ON user_achievements(user_id)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_user_achievements_achievement_id ON user_achievements(achievement_id)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_user_achievements_is_unlocked ON user_achievements(is_unlocked)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_user_achievements_user_id_achievement_id ON user_achievements(user_id, achievement_id)")
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE achievements ADD COLUMN shape_name TEXT NOT NULL DEFAULT 'clover_4_leaf'")
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN media_format TEXT DEFAULT NULL")
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN media_start_year INTEGER DEFAULT NULL")
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN media_genres TEXT DEFAULT NULL")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN media_studios TEXT DEFAULT NULL")
    }
}

val MIGRATION_14_15 = object : Migration(14, 15) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN id_mal INTEGER DEFAULT NULL")
        connection.execSQL("ALTER TABLE media_list_entries ADD COLUMN id_mal_checked_at INTEGER DEFAULT NULL")
        connection.execSQL("CREATE INDEX IF NOT EXISTS index_media_list_entries_id_mal ON media_list_entries(id_mal)")
    }
}

val MIGRATION_15_16 = object : Migration(15, 16) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `media_next_airing` (`media_id` INTEGER NOT NULL, `next_episode` INTEGER, `next_airing_at` INTEGER, `fetched_at` INTEGER NOT NULL, PRIMARY KEY(`media_id`))"
        )
    }
}

val MIGRATION_16_17 = object : Migration(16, 17) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `media_detail_cache` (`media_id` INTEGER NOT NULL, `media_type` TEXT NOT NULL, `json` TEXT NOT NULL, `fetched_at` INTEGER NOT NULL, PRIMARY KEY(`media_id`, `media_type`))"
        )
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_media_detail_cache_fetched_at` ON `media_detail_cache` (`fetched_at`)"
        )
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `favorite_media` (`media_id` INTEGER NOT NULL, `media_type` TEXT NOT NULL, `added_at` INTEGER NOT NULL, PRIMARY KEY(`media_id`, `media_type`))"
        )
    }
}

val MIGRATION_17_18 = object : Migration(17, 18) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE favorite_media ADD COLUMN title TEXT DEFAULT NULL")
        connection.execSQL("ALTER TABLE favorite_media ADD COLUMN cover_image_url TEXT DEFAULT NULL")
        connection.execSQL("ALTER TABLE favorite_media ADD COLUMN synced_at INTEGER DEFAULT NULL")
    }
}
