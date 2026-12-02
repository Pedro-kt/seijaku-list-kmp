package com.yumedev.seijakulistkmp.features.achievements.presentation.utils

import androidx.compose.ui.graphics.vector.ImageVector
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.*

object AchievementIconMapper {
    fun getIcon(iconName: String): ImageVector {
        return when (iconName) {
            "explore" -> TablerIcons.Outlined.Compass
            "hiking" -> TablerIcons.Outlined.Walk
            "landscape" -> TablerIcons.Outlined.Mountain
            "interests" -> TablerIcons.Outlined.Atom2
            "play_circle" -> TablerIcons.Outlined.PlayerPlay
            "smart_display" -> TablerIcons.Outlined.DeviceTv
            "fast_forward" -> TablerIcons.Outlined.PlayerSkipForward
            "speed" -> TablerIcons.Outlined.Gauge
            "video_library" -> TablerIcons.Outlined.Video
            "movie" -> TablerIcons.Outlined.Movie
            "bookmark_add" -> TablerIcons.Outlined.BookmarkPlus
            "bookmark_added" -> TablerIcons.Outlined.Bookmark
            "done_all" -> TablerIcons.Outlined.Checks
            "task_alt" -> TablerIcons.Outlined.CircleCheck
            "collections_bookmark" -> TablerIcons.Outlined.Bookmarks
            "library_books" -> TablerIcons.Outlined.Books
            "shelves" -> TablerIcons.Outlined.Layout2
            "rate_review" -> TablerIcons.Outlined.MessageStar
            "reviews" -> TablerIcons.Outlined.Messages
            "star" -> TablerIcons.Outlined.Star
            "stars" -> TablerIcons.Outlined.Stars
            "balance" -> TablerIcons.Outlined.Scale
            "verified" -> TablerIcons.Outlined.RosetteDiscountCheck
            "emoji_events" -> TablerIcons.Outlined.Trophy
            "military_tech" -> TablerIcons.Outlined.Medal
            "workspace_premium" -> TablerIcons.Outlined.Award
            "hotel_class" -> TablerIcons.Outlined.Sparkles
            "diamond" -> TablerIcons.Outlined.Diamond
            "volunteer_activism" -> TablerIcons.Outlined.Heart
            "favorite" -> TablerIcons.Outlined.Heart
            "emoji_food_beverage" -> TablerIcons.Outlined.Coffee
            "auto_stories" -> TablerIcons.Outlined.Book
            "menu_book" -> TablerIcons.Outlined.Book
            "import_contacts" -> TablerIcons.Outlined.Book2
            "local_library" -> TablerIcons.Outlined.BuildingCommunity
            "bolt" -> TablerIcons.Outlined.Bolt
            "bedtime" -> TablerIcons.Outlined.Moon
            "hourglass_empty" -> TablerIcons.Outlined.Hourglass
            "donut_large" -> TablerIcons.Outlined.CircleDotted
            "palette" -> TablerIcons.Outlined.Palette
            "link" -> TablerIcons.Outlined.Link
            else -> TablerIcons.Outlined.Trophy
        }
    }
}
