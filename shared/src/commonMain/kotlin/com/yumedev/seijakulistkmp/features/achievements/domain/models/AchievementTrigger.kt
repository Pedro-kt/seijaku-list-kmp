package com.yumedev.seijakulistkmp.features.achievements.domain.models

import com.yumedev.seijakulistkmp.core.domain.model.MediaType

sealed class AchievementTrigger {
    data class MediaAdded(
        val mediaId: Int,
        val mediaType: MediaType
    ) : AchievementTrigger()

    data class ProgressUpdated(
        val entryId: Long,
        val newProgress: Int
    ) : AchievementTrigger()

    data class MediaCompleted(
        val entryId: Long
    ) : AchievementTrigger()

    data class RatingGiven(
        val entryId: Long,
        val score: Float
    ) : AchievementTrigger()

    data class EntryUpdated(
        val entryId: Long
    ) : AchievementTrigger()

    data class FavoriteEpisodeAdded(
        val episodeId: Long
    ) : AchievementTrigger()

    data object AppOpened : AchievementTrigger()
}
