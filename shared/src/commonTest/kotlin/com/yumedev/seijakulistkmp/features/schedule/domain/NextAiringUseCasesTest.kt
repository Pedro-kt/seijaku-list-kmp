package com.yumedev.seijakulistkmp.features.schedule.domain

import com.yumedev.seijakulistkmp.features.schedule.FakeNextAiringRepository
import com.yumedev.seijakulistkmp.features.schedule.FakeWatchingListRepository
import com.yumedev.seijakulistkmp.features.schedule.domain.model.NextAiring
import com.yumedev.seijakulistkmp.features.schedule.domain.model.UpcomingEpisode
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.GetUserUpcomingEpisodesUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.ObserveNextAiringUseCase
import com.yumedev.seijakulistkmp.features.schedule.listEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NextAiringUseCasesTest {

    private val now = 1_000_000L
    private val hour = 3_600L
    private val listRepository = FakeWatchingListRepository()
    private val nextAiringRepository = FakeNextAiringRepository()

    @Test
    fun `observe returns next airing only for anime being watched`() = runTest {
        listRepository.entries.value = listOf(
            listEntry(1),
            listEntry(2, status = MediaListStatus.PLANNING)
        )
        nextAiringRepository.nextAiring.value = mapOf(
            1 to NextAiring(1, 8, now + hour),
            2 to NextAiring(2, 1, now + hour)
        )

        val result = ObserveNextAiringUseCase(listRepository, nextAiringRepository)().first()

        assertEquals(setOf(1), result.keys)
    }

    @Test
    fun `upcoming episodes keep the 48 hour window, watching only, sorted by airing time`() = runTest {
        listRepository.entries.value = listOf(
            listEntry(1, title = "Frieren"),
            listEntry(2, title = "Dandadan"),
            listEntry(3, title = "One Piece"),
            listEntry(4, status = MediaListStatus.PAUSED),
            listEntry(5, title = "Aired")
        )
        nextAiringRepository.nextAiring.value = mapOf(
            1 to NextAiring(1, 8, now + 20 * hour),
            2 to NextAiring(2, 3, now + 2 * hour),
            3 to NextAiring(3, 1120, now + 72 * hour),
            4 to NextAiring(4, 5, now + hour),
            5 to NextAiring(5, 2, now - hour)
        )

        val result = GetUserUpcomingEpisodesUseCase(nextAiringRepository, listRepository) { now }().first()

        assertEquals(
            listOf(
                UpcomingEpisode(2, "Dandadan", 3, now + 2 * hour),
                UpcomingEpisode(1, "Frieren", 8, now + 20 * hour)
            ),
            result
        )
    }
}
