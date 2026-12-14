package com.yumedev.seijakulistkmp.core.review

import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.AddToListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ReviewOnCompletionTest {

    private val now = 1_000L * DAY_MILLIS
    private val store = FakeReviewPromptStore(eligibleState(now))
    private val flag = FakeInAppReviewFeatureFlag()
    private val requests = ReviewRequests()
    private val repository = FakeCompletionRepository()
    private val requestReview = RequestReviewIfEligibleUseCase(store, flag, requests, now = { now })
    private val statistics = UpdateProfileStatisticsUseCase(FakeProfileRepository())
    private val updateEntry = UpdateListEntryUseCase(repository, statistics, requestReview)
    private val addToList = AddToListUseCase(repository, statistics, requestReview)
    private val mediaInfo = CachedMediaInfo(
        title = "Frieren",
        coverImage = null,
        totalEpisodes = 28,
        totalChapters = null,
        totalVolumes = null
    )

    private fun TestScope.collectRequests(): MutableList<Unit> {
        val received = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            requests.events.collect {
                received += it
                requests.release()
            }
        }
        runCurrent()
        return received
    }

    @Test
    fun completingAnEntryRequestsAReview() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)

        updateEntry(1, MediaType.ANIME, status = MediaListStatus.COMPLETED)

        assertEquals(1, received.size)
    }

    @Test
    fun reachingTheLastEpisodeRequestsAReview() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)

        updateEntry(1, MediaType.ANIME, progress = 28)

        assertEquals(1, received.size)
    }

    @Test
    fun editingAnEntryThatWasAlreadyCompletedDoesNotRequest() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.COMPLETED)

        updateEntry(1, MediaType.ANIME, score = 9f)

        assertTrue(received.isEmpty())
    }

    @Test
    fun otherStatusesDoNotRequest() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)
        repository.resultStatus = MediaListStatus.PAUSED

        updateEntry(1, MediaType.ANIME, status = MediaListStatus.PAUSED)

        assertTrue(received.isEmpty())
    }

    @Test
    fun failedSaveDoesNotRequest() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)
        repository.fail = true

        updateEntry(1, MediaType.ANIME, status = MediaListStatus.COMPLETED)

        assertTrue(received.isEmpty())
    }

    @Test
    fun airingStatusRefreshDoesNotRequest() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)

        updateEntry(1, MediaType.ANIME, mediaStatus = "FINISHED")

        assertTrue(received.isEmpty())
    }

    @Test
    fun addingAsCompletedRequestsAReview() = runTest {
        val received = collectRequests()

        addToList(1, MediaType.ANIME, MediaListStatus.COMPLETED, mediaInfo)

        assertEquals(1, received.size)
    }

    @Test
    fun addingWithAnotherStatusDoesNotRequest() = runTest {
        val received = collectRequests()

        addToList(1, MediaType.ANIME, MediaListStatus.PLANNING, mediaInfo)

        assertTrue(received.isEmpty())
    }

    @Test
    fun ineligibleStateOrDisabledFlagDoesNotRequest() = runTest {
        val received = collectRequests()
        repository.existing = entry(MediaListStatus.CURRENT)
        flag.enabled = false

        updateEntry(1, MediaType.ANIME, status = MediaListStatus.COMPLETED)

        assertTrue(received.isEmpty())
    }

    @Test
    fun withoutAnActiveScreenNothingIsPending() {
        assertFalse(requests.request())
        assertFalse(requestReview())
    }

    @Test
    fun aSecondRequestIsIgnoredWhileOneIsPending() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { requests.events.collect { } }
        runCurrent()

        assertTrue(requests.request())
        assertFalse(requests.request())

        requests.release()
        assertTrue(requests.request())
    }
}
