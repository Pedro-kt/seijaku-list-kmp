package com.yumedev.seijakulistkmp.features.tracking.domain.validator

import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ProgressUpdate
import com.yumedev.seijakulistkmp.features.tracking.domain.model.ValidationError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class MediaListValidatorTest {

    @Test
    fun maxIsTotalForFinishedMedia() {
        assertEquals(24, MediaListValidator.getMaxAllowedProgress(24, "FINISHED"))
    }

    @Test
    fun maxIsTotalMinusOneForReleasingWithoutLatest() {
        assertEquals(11, MediaListValidator.getMaxAllowedProgress(12, "RELEASING"))
    }

    @Test
    fun maxIsLatestReleasedForReleasing() {
        assertEquals(10, MediaListValidator.getMaxAllowedProgress(null, "RELEASING", latestReleased = 10))
        assertEquals(9, MediaListValidator.getMaxAllowedProgress(12, "RELEASING", latestReleased = 9))
    }

    @Test
    fun latestReleasedNeverExceedsTotal() {
        assertEquals(12, MediaListValidator.getMaxAllowedProgress(12, "RELEASING", latestReleased = 13))
    }

    @Test
    fun maxIsGenericCapWithoutData() {
        assertEquals(9999, MediaListValidator.getMaxAllowedProgress(null, "RELEASING"))
        assertEquals(9999, MediaListValidator.getMaxAllowedProgress(null, null))
        assertEquals(9999, MediaListValidator.getMaxAllowedProgress(null, "FINISHED"))
    }

    @Test
    fun latestReleasedIsPreviousToNextAiring() {
        assertEquals(
            1180,
            MediaListValidator.latestReleasedEpisode(1181, 2_000L, null, "RELEASING", nowSeconds = 1_000L)
        )
    }

    @Test
    fun nextEpisodeCountsAsReleasedOnceAiringTimePassed() {
        assertEquals(
            10,
            MediaListValidator.latestReleasedEpisode(10, 1_000L, 12, "RELEASING", nowSeconds = 1_500L)
        )
    }

    @Test
    fun latestReleasedIsTotalForFinishedMedia() {
        assertEquals(24, MediaListValidator.latestReleasedEpisode(null, null, 24, "FINISHED", nowSeconds = 0L))
    }

    @Test
    fun latestReleasedIsUnknownWithoutData() {
        assertNull(MediaListValidator.latestReleasedEpisode(null, null, null, "RELEASING", nowSeconds = 0L))
        assertNull(MediaListValidator.latestReleasedEpisode(null, null, 12, "RELEASING", nowSeconds = 0L))
    }

    @Test
    fun incrementDoesNotCompleteReleasingMedia() {
        assertNull(MediaListValidator.resolveIncrement(MediaListStatus.CURRENT, 11, 12, "RELEASING"))
        assertEquals(
            ProgressUpdate(11, null),
            MediaListValidator.resolveIncrement(MediaListStatus.CURRENT, 10, 12, "RELEASING")
        )
    }

    @Test
    fun incrementCompletesFinishedMediaAtTotal() {
        assertEquals(
            ProgressUpdate(24, MediaListStatus.COMPLETED),
            MediaListValidator.resolveIncrement(MediaListStatus.CURRENT, 23, 24, "FINISHED")
        )
    }

    @Test
    fun incrementRequiresActiveStatus() {
        assertNull(MediaListValidator.resolveIncrement(MediaListStatus.PAUSED, 3, 24, "FINISHED"))
    }

    @Test
    fun incrementStopsAtGenericCap() {
        assertNull(MediaListValidator.resolveIncrement(MediaListStatus.CURRENT, 9999, null, null))
    }

    @Test
    fun jumpKeepsStatusWhileWatching() {
        assertEquals(
            ProgressUpdate(1150, null),
            MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 1150, null, "RELEASING", latestReleased = 1180)
        )
    }

    @Test
    fun jumpFromPlanningStartsWatching() {
        assertEquals(
            ProgressUpdate(5, MediaListStatus.CURRENT),
            MediaListValidator.resolveProgressJump(MediaListStatus.PLANNING, 5, 24, "FINISHED")
        )
    }

    @Test
    fun jumpToTotalCompletesFinishedMedia() {
        assertEquals(
            ProgressUpdate(24, MediaListStatus.COMPLETED),
            MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 24, 24, "FINISHED")
        )
    }

    @Test
    fun jumpToLatestReleasedKeepsWatching() {
        assertEquals(
            ProgressUpdate(10, null),
            MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 10, null, "RELEASING", latestReleased = 10)
        )
    }

    @Test
    fun jumpAboveMaxIsRejected() {
        assertNull(MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 15, null, "RELEASING", latestReleased = 10))
        assertNull(MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 10000, null, null))
        assertNull(MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, -1, null, null))
    }

    @Test
    fun jumpIsNotOfferedForCompletedEntries() {
        assertNull(MediaListValidator.resolveProgressJump(MediaListStatus.COMPLETED, 3, 24, "FINISHED"))
    }

    @Test
    fun jumpBackwardsIsAllowed() {
        assertEquals(
            ProgressUpdate(3, null),
            MediaListValidator.resolveProgressJump(MediaListStatus.CURRENT, 3, 24, "FINISHED")
        )
    }

    @Test
    fun consistencyRejectsProgressAboveGenericCap() {
        val result = MediaListValidator.validateStatusProgressConsistency(MediaListStatus.CURRENT, 10000, null)
        val invalid = assertIs<MediaListValidator.ValidationResult.Invalid>(result)
        assertEquals(ValidationError.ProgressExceedsMaxAllowed(9999), invalid.error)
    }

    @Test
    fun consistencyRejectsProgressAboveLatestReleased() {
        val result = MediaListValidator.validateStatusProgressConsistency(
            MediaListStatus.CURRENT, 11, null, "RELEASING", latestReleased = 10
        )
        val invalid = assertIs<MediaListValidator.ValidationResult.Invalid>(result)
        assertEquals(ValidationError.ProgressExceedsMaxAllowed(10), invalid.error)
    }
}
