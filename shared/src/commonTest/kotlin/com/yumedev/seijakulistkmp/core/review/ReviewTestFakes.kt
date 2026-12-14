package com.yumedev.seijakulistkmp.core.review

import com.russhwolf.settings.Settings
import com.yumedev.seijakulistkmp.core.domain.model.MediaType
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.features.profile.domain.model.UserProfile
import com.yumedev.seijakulistkmp.features.profile.domain.repository.ProfileRepository
import com.yumedev.seijakulistkmp.features.schedule.FakeWatchingListRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.model.CachedMediaInfo
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListEntry
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListPriority
import com.yumedev.seijakulistkmp.features.tracking.domain.model.MediaListStatus
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal const val DAY_MILLIS = 24L * 60 * 60 * 1000

internal class FakeSettings : Settings {
    private val values = mutableMapOf<String, Any>()
    override val keys: Set<String> get() = values.keys
    override val size: Int get() = values.size
    override fun clear() = values.clear()
    override fun remove(key: String) {
        values.remove(key)
    }
    override fun hasKey(key: String): Boolean = key in values
    override fun putInt(key: String, value: Int) {
        values[key] = value
    }
    override fun getInt(key: String, defaultValue: Int): Int = values[key] as? Int ?: defaultValue
    override fun getIntOrNull(key: String): Int? = values[key] as? Int
    override fun putLong(key: String, value: Long) {
        values[key] = value
    }
    override fun getLong(key: String, defaultValue: Long): Long = values[key] as? Long ?: defaultValue
    override fun getLongOrNull(key: String): Long? = values[key] as? Long
    override fun putString(key: String, value: String) {
        values[key] = value
    }
    override fun getString(key: String, defaultValue: String): String = values[key] as? String ?: defaultValue
    override fun getStringOrNull(key: String): String? = values[key] as? String
    override fun putFloat(key: String, value: Float) {
        values[key] = value
    }
    override fun getFloat(key: String, defaultValue: Float): Float = values[key] as? Float ?: defaultValue
    override fun getFloatOrNull(key: String): Float? = values[key] as? Float
    override fun putDouble(key: String, value: Double) {
        values[key] = value
    }
    override fun getDouble(key: String, defaultValue: Double): Double = values[key] as? Double ?: defaultValue
    override fun getDoubleOrNull(key: String): Double? = values[key] as? Double
    override fun putBoolean(key: String, value: Boolean) {
        values[key] = value
    }
    override fun getBoolean(key: String, defaultValue: Boolean): Boolean = values[key] as? Boolean ?: defaultValue
    override fun getBooleanOrNull(key: String): Boolean? = values[key] as? Boolean
}

internal class FakeReviewPromptStore(var state: ReviewPromptState) : ReviewPromptStore {
    override fun read(): ReviewPromptState = state
    override fun recordLaunch(nowMillis: Long) = Unit
    override fun markPrompted(nowMillis: Long) {
        state = state.copy(lastPromptMillis = nowMillis)
    }
}

internal class FakeInAppReviewFeatureFlag(var enabled: Boolean = true) : InAppReviewFeatureFlag {
    override fun isEnabled(): Boolean = enabled
}

internal fun eligibleState(now: Long) = ReviewPromptState(
    firstLaunchMillis = now - 10 * DAY_MILLIS,
    launchCount = 10,
    lastPromptMillis = null
)

internal fun entry(status: MediaListStatus) = MediaListEntry(
    id = 1,
    mediaId = 1,
    mediaType = MediaType.ANIME,
    status = status,
    progress = 0,
    progressVolumes = null,
    repeatCount = 0,
    score = null,
    startDate = null,
    finishDate = null,
    notes = null,
    priority = MediaListPriority.MEDIUM,
    createdAt = 0,
    updatedAt = 0,
    mediaInfo = null
)

internal class FakeCompletionRepository(
    private val delegate: MediaListRepository = FakeWatchingListRepository()
) : MediaListRepository by delegate {
    var existing: MediaListEntry? = null
    var resultStatus: MediaListStatus = MediaListStatus.COMPLETED
    var fail = false

    override suspend fun getEntry(mediaId: Int, mediaType: MediaType): Result<MediaListEntry?> =
        Result.Success(existing)

    override suspend fun updateEntry(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus?,
        progress: Int?,
        progressVolumes: Int?,
        score: Float?,
        startDate: String?,
        finishDate: String?,
        notes: String?,
        repeatCount: Int?,
        priority: MediaListPriority?,
        mediaStatus: String?
    ): Result<MediaListEntry> =
        if (fail) Result.Failure(IllegalStateException("boom")) else Result.Success(entry(resultStatus))

    override suspend fun updateCachedMediaStatus(
        mediaId: Int,
        mediaType: MediaType,
        mediaStatus: String
    ): Result<MediaListEntry> = Result.Success(entry(existing?.status ?: MediaListStatus.CURRENT))

    override suspend fun addToList(
        mediaId: Int,
        mediaType: MediaType,
        status: MediaListStatus,
        mediaInfo: CachedMediaInfo,
        progress: Int?,
        progressVolumes: Int?,
        score: Float?,
        startDate: String?,
        notes: String?,
        repeatCount: Int?,
        priority: MediaListPriority?,
        idMal: Int?
    ): Result<MediaListEntry> =
        if (fail) Result.Failure(IllegalStateException("boom")) else Result.Success(entry(status))
}

internal class FakeProfileRepository : ProfileRepository {
    override fun getCurrentProfile(): Flow<UserProfile?> = flowOf(null)
    override suspend fun getCurrentProfileSync(): UserProfile? = null
    override suspend fun updateProfile(profile: UserProfile): Result<Unit> = Result.Success(Unit)
    override suspend fun updateProfileInfo(name: String, about: String?): Result<UserProfile> = unused()
    override suspend fun createOrUpdateLocalProfile(
        name: String,
        about: String?,
        avatarUrl: String?,
        bannerUrl: String?
    ): Result<UserProfile> = unused()
    override suspend fun uploadAndUpdateAvatar(imageUri: String): Result<UserProfile> = unused()
    override suspend fun uploadAndUpdateBanner(imageUri: String): Result<UserProfile> = unused()
    override suspend fun removeAvatar(): Result<UserProfile> = unused()
    override suspend fun removeBanner(): Result<UserProfile> = unused()
    override suspend fun syncWithAnilist(): Result<UserProfile> = unused()
    override suspend fun updateStatistics(): Result<Unit> = Result.Success(Unit)
    override suspend fun hasLocalProfile(): Boolean = false
    override suspend fun ensureLocalProfileExists(): Result<UserProfile> = unused()

    private fun unused(): Nothing = error("Not used in these tests")
}
