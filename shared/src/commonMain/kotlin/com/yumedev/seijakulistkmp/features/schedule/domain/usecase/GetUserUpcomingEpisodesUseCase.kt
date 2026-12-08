package com.yumedev.seijakulistkmp.features.schedule.domain.usecase

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.schedule.domain.model.UpcomingEpisode
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.Clock

class GetUserUpcomingEpisodesUseCase(
    private val nextAiringRepository: NextAiringRepository,
    private val mediaListRepository: MediaListRepository,
    private val nowEpochSeconds: () -> Long = { Clock.System.now().epochSeconds }
) {
    operator fun invoke(): Flow<List<UpcomingEpisode>> {
        val now = nowEpochSeconds()
        val windowEnd = now + WINDOW_SECONDS

        return combine(
            nextAiringRepository.observeNextAiring(),
            mediaListRepository.observeList(
                mediaType = MediaType.ANIME,
                status = MediaListStatus.CURRENT
            )
        ) { nextAiring, watching ->
            watching.mapNotNull { entry ->
                val next = nextAiring[entry.mediaId] ?: return@mapNotNull null
                if (next.airingAt < now || next.airingAt > windowEnd) return@mapNotNull null
                UpcomingEpisode(
                    mediaId = entry.mediaId,
                    mediaTitle = entry.mediaInfo?.title.orEmpty(),
                    episode = next.episode,
                    airingAt = next.airingAt
                )
            }.sortedBy { it.airingAt }
        }
    }

    private companion object {
        const val WINDOW_SECONDS = 48 * 60 * 60L
    }
}
