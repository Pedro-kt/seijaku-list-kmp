package com.yumedev.seijakulistkmp.features.profile.data.repository

import com.yumedev.seijakulistkmp.core.common.ApplicationScope
import com.yumedev.seijakulistkmp.core.domain.model.Result
import com.yumedev.seijakulistkmp.core.domain.model.resultOf
import com.yumedev.seijakulistkmp.core.utils.ImageReader
import com.yumedev.seijakulistkmp.features.profile.data.local.dao.UserProfileDao
import com.yumedev.seijakulistkmp.features.profile.data.local.entity.UserProfileEntity
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirebaseStorageDataSource
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirestoreProfileDataSource
import com.yumedev.seijakulistkmp.features.profile.data.remote.dto.ProfileImageDto
import com.yumedev.seijakulistkmp.features.profile.data.statistics.ListStatistics
import com.yumedev.seijakulistkmp.features.profile.domain.model.ProfileImage
import com.yumedev.seijakulistkmp.features.profile.domain.model.UserProfile
import com.yumedev.seijakulistkmp.features.profile.domain.repository.ProfileRepository
import com.yumedev.seijakulistkmp.features.tracking.data.local.dao.MediaListDao
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

class ProfileRepositoryImpl(
    private val userProfileDao: UserProfileDao,
    private val mediaListDao: MediaListDao,
    private val firebaseStorageDataSource: FirebaseStorageDataSource,
    private val firestoreProfileDataSource: FirestoreProfileDataSource,
    private val imageReader: ImageReader,
    private val applicationScope: ApplicationScope,
) : ProfileRepository {

    override fun getCurrentProfile(): Flow<UserProfile?> {
        return userProfileDao.getCurrentProfile().map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun getCurrentProfileSync(): UserProfile? {
        return userProfileDao.getCurrentProfileSync()?.toDomain()
    }

    override suspend fun updateProfile(profile: UserProfile): Result<Unit> = resultOf {
        val entity = UserProfileEntity.fromDomain(profile)
        userProfileDao.updateProfile(entity)
    }

    override suspend fun updateProfileInfo(name: String, about: String?): Result<UserProfile> {
        val existing = userProfileDao.getCurrentProfileSync()
        val result = if (existing == null) {
            createOrUpdateLocalProfile(name = name, about = about)
        } else {
            resultOf {
                val updated = existing.copy(
                    name = name,
                    about = about,
                    updatedAt = Clock.System.now().toEpochMilliseconds(),
                )
                userProfileDao.upsertProfile(updated)
                updated.toDomain()
            }
        }
        if (result is Result.Success) {
            uploadProfileInfo(result.data)
        }
        return result
    }

    private fun uploadProfileInfo(profile: UserProfile) {
        val user = Firebase.auth.currentUser ?: return
        if (user.isAnonymous) return
        val updates = mapOf(
            "name" to profile.name,
            "about" to profile.about,
            "updatedAt" to profile.updatedAt.toEpochMilliseconds(),
        )
        applicationScope.launch {
            try {
                firestoreProfileDataSource.updateProfile(user.uid, updates)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Unit
            }
        }
    }

    override suspend fun createOrUpdateLocalProfile(
        name: String,
        about: String?,
        avatarUrl: String?,
        bannerUrl: String?,
    ): Result<UserProfile> = resultOf {
        val existing = userProfileDao.getCurrentProfileSync()
        val now = Clock.System.now().toEpochMilliseconds()

        val profile = if (existing != null) {
            existing.copy(
                name = name,
                about = about,
                avatarLarge = avatarUrl,
                avatarMedium = avatarUrl,
                banner = bannerUrl,
                updatedAt = now,
            )
        } else {
            UserProfileEntity(
                id = 1,
                anilistId = null,
                name = name,
                about = about,
                avatarLarge = avatarUrl,
                avatarMedium = avatarUrl,
                banner = bannerUrl,
                isLocal = true,
                createdAt = now,
                updatedAt = now,
            )
        }

        userProfileDao.upsertProfile(profile)
        profile.toDomain()
    }

    override suspend fun syncWithAnilist(): Result<UserProfile> {
        // TODO: Implement when Anilist authentication is ready
        return Result.failure(NotImplementedError("Anilist sync not yet implemented"))
    }

    override suspend fun updateStatistics(): Result<Unit> = resultOf {
        val profile = userProfileDao.getCurrentProfileSync()
            ?: throw IllegalStateException("No profile exists")

        val stats = ListStatistics.from(mediaListDao.getAllEntries())

        val now = Clock.System.now().toEpochMilliseconds()

        userProfileDao.updateStatistics(
            profileId = profile.id,
            animeCount = stats.animeCount,
            animeMeanScore = stats.animeMeanScore,
            minutesWatched = stats.minutesWatched,
            episodesWatched = stats.episodesWatched,
            mangaCount = stats.mangaCount,
            mangaMeanScore = stats.mangaMeanScore,
            chaptersRead = stats.chaptersRead,
            volumesRead = stats.volumesRead,
            updatedAt = now,
        )
    }

    override suspend fun hasLocalProfile(): Boolean {
        return userProfileDao.hasLocalProfile()
    }

    override suspend fun ensureLocalProfileExists(): Result<UserProfile> = resultOf {
        if (!hasLocalProfile()) {
            val defaultProfile = UserProfileEntity.createDefault()
            userProfileDao.upsertProfile(defaultProfile)
            defaultProfile.toDomain()
        } else {
            userProfileDao.getCurrentProfileSync()?.toDomain()
                ?: throw IllegalStateException("Profile should exist but was not found")
        }
    }

    override suspend fun uploadAndUpdateAvatar(imageUri: String): Result<UserProfile> = resultOf {
        val userId = Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated")

        val imageBytes = imageReader.readImageBytes(imageUri)

        val uploadResult = firebaseStorageDataSource.uploadAvatar(userId, imageBytes)
        val avatarUrl = when (uploadResult) {
            is Result.Success<String> -> uploadResult.data
            is Result.Failure -> throw uploadResult.exception
        }

        val currentProfile = userProfileDao.getCurrentProfileSync()
            ?: throw IllegalStateException("No profile exists")

        val oldAvatarUrl = currentProfile.avatarLarge
        if (oldAvatarUrl != null && oldAvatarUrl.contains("firebase")) {
            firebaseStorageDataSource.deleteImage(oldAvatarUrl)
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val updatedProfile = currentProfile.copy(
            avatarLarge = avatarUrl,
            avatarMedium = avatarUrl,
            updatedAt = now,
        )

        userProfileDao.upsertProfile(updatedProfile)

        val updates = mapOf(
            "avatar" to ProfileImageDto(
                large = avatarUrl,
                medium = avatarUrl
            ),
            "updatedAt" to now
        )

        when (val firestoreResult = firestoreProfileDataSource.updateProfile(userId, updates)) {
            is Result.Failure -> throw firestoreResult.exception
            else -> {}
        }

        updatedProfile.toDomain()
    }

    override suspend fun uploadAndUpdateBanner(imageUri: String): Result<UserProfile> = resultOf {
        val userId = Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated")

        val imageBytes = imageReader.readImageBytes(imageUri)

        val uploadResult = firebaseStorageDataSource.uploadBanner(userId, imageBytes)
        val bannerUrl = when (uploadResult) {
            is Result.Success<String> -> uploadResult.data
            is Result.Failure -> throw uploadResult.exception
        }

        val currentProfile = userProfileDao.getCurrentProfileSync()
            ?: throw IllegalStateException("No profile exists")

        val oldBannerUrl = currentProfile.banner
        if (oldBannerUrl != null && oldBannerUrl.contains("firebase")) {
            firebaseStorageDataSource.deleteImage(oldBannerUrl)
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val updatedProfile = currentProfile.copy(
            banner = bannerUrl,
            updatedAt = now,
        )

        userProfileDao.upsertProfile(updatedProfile)

        val updates = mapOf(
            "banner" to bannerUrl,
            "updatedAt" to now
        )

        when (val firestoreResult = firestoreProfileDataSource.updateProfile(userId, updates)) {
            is Result.Failure -> throw firestoreResult.exception
            else -> {}
        }

        updatedProfile.toDomain()
    }

    override suspend fun removeAvatar(): Result<UserProfile> = resultOf {
        val userId = Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated")

        val currentProfile = userProfileDao.getCurrentProfileSync()
            ?: throw IllegalStateException("No profile exists")

        val oldAvatarUrl = currentProfile.avatarLarge
        if (oldAvatarUrl != null && oldAvatarUrl.contains("firebase")) {
            firebaseStorageDataSource.deleteImage(oldAvatarUrl)
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val updatedProfile = currentProfile.copy(
            avatarLarge = null,
            avatarMedium = null,
            updatedAt = now,
        )

        userProfileDao.upsertProfile(updatedProfile)

        val updates = mapOf<String, Any?>(
            "avatar" to null,
            "updatedAt" to now
        )

        when (val firestoreResult = firestoreProfileDataSource.updateProfile(userId, updates)) {
            is Result.Failure -> throw firestoreResult.exception
            else -> {}
        }

        updatedProfile.toDomain()
    }

    override suspend fun removeBanner(): Result<UserProfile> = resultOf {
        val userId = Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated")

        val currentProfile = userProfileDao.getCurrentProfileSync()
            ?: throw IllegalStateException("No profile exists")

        val oldBannerUrl = currentProfile.banner
        if (oldBannerUrl != null && oldBannerUrl.contains("firebase")) {
            firebaseStorageDataSource.deleteImage(oldBannerUrl)
        }

        val now = Clock.System.now().toEpochMilliseconds()
        val updatedProfile = currentProfile.copy(
            banner = null,
            updatedAt = now,
        )

        userProfileDao.upsertProfile(updatedProfile)

        val updates = mapOf<String, Any?>(
            "banner" to null,
            "updatedAt" to now
        )

        when (val firestoreResult = firestoreProfileDataSource.updateProfile(userId, updates)) {
            is Result.Failure -> throw firestoreResult.exception
            else -> {}
        }

        updatedProfile.toDomain()
    }
}
