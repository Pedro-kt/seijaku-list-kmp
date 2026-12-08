package com.yumedev.seijakulistkmp.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.yumedev.seijakulistkmp.core.utils.ImageReader
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirebaseStorageDataSource
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirestoreProfileDataSource
import com.yumedev.seijakulistkmp.features.profile.data.repository.ProfileRepositoryImpl
import com.yumedev.seijakulistkmp.features.tracking.data.local.migrations.MIGRATION_2_3
import com.yumedev.seijakulistkmp.features.profile.domain.repository.ProfileRepository
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.EnsureLocalProfileExistsUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.GetCurrentProfileUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileStatisticsUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UpdateProfileUseCase
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.UploadPendingProfileInfoUseCase
import com.yumedev.seijakulistkmp.features.profile.presentation.ProfileViewModel
import com.yumedev.seijakulistkmp.features.tracking.data.export.MALXmlMapper
import com.yumedev.seijakulistkmp.features.tracking.data.local.MIGRATION_5_6
import com.yumedev.seijakulistkmp.features.tracking.data.local.MIGRATION_6_7
import com.yumedev.seijakulistkmp.features.tracking.data.local.MIGRATION_7_8
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabaseBuilder
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListMediaLookupDataSource
import com.yumedev.seijakulistkmp.features.tracking.data.repository.MalImportExportRepositoryImpl
import com.yumedev.seijakulistkmp.features.tracking.data.repository.MediaListRepositoryImpl
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MalIdBackfillScheduler
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaMetadataBackfillScheduler
import com.yumedev.seijakulistkmp.features.tracking.data.sync.MediaListSyncScheduler
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MalImportExportRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.repository.MediaListRepository
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.AddToListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.CheckInListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ExportToMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetFavoriteMediaUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetListStatsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.GetMediaListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ImportFromMALUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFavoriteUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RemoveFromListUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ReorderFavoritesUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveAllImportConflictsUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.ResolveImportConflictUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SetMediaAsFavoriteUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.RestoreListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.UpdateListEntryUseCase
import com.yumedev.seijakulistkmp.features.tracking.presentation.animelist.UserAnimeListViewModel
import com.yumedev.seijakulistkmp.features.tracking.presentation.mangalist.UserMangaListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val trackingModule = module {
    single<TrackingDatabase> {
        TrackingDatabaseBuilder.create()
            .setDriver(BundledSQLiteDriver())
            .addMigrations(MIGRATION_2_3, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
            .build()
    }

    single { get<TrackingDatabase>().mediaListDao() }
    single { get<TrackingDatabase>().userProfileDao() }
    single { get<TrackingDatabase>().airingScheduleDao() }
    single { get<TrackingDatabase>().mediaNextAiringDao() }
    single { get<TrackingDatabase>().favoriteEpisodeDao() }

    singleOf(::MALXmlMapper)
    singleOf(::MediaListSyncScheduler)
    singleOf(::AniListMediaLookupDataSource)
    singleOf(::MalIdBackfillScheduler)
    singleOf(::MediaMetadataBackfillScheduler)
    singleOf(::MalImportExportRepositoryImpl) bind MalImportExportRepository::class
    single<MediaListRepository> {
        MediaListRepositoryImpl(
            mediaListDao = get(),
            syncScheduler = get(),
            metadataBackfillScheduler = get()
        )
    }
    singleOf(::FirebaseStorageDataSource)
    singleOf(::FirestoreProfileDataSource)
    single<ProfileRepository> {
        ProfileRepositoryImpl(
            userProfileDao = get(),
            mediaListDao = get(),
            firebaseStorageDataSource = get(),
            firestoreProfileDataSource = get(),
            imageReader = get(),
            applicationScope = get()
        )
    }

    factoryOf(::GetCurrentProfileUseCase)
    factoryOf(::UpdateProfileUseCase)
    factoryOf(::UploadPendingProfileInfoUseCase)
    factoryOf(::UpdateProfileStatisticsUseCase)
    factoryOf(::EnsureLocalProfileExistsUseCase)

    factoryOf(::AddToListUseCase)
    factoryOf(::UpdateListEntryUseCase)
    factoryOf(::RestoreListEntryUseCase)
    factoryOf(::RemoveFromListUseCase)
    factoryOf(::GetMediaListUseCase)
    factoryOf(::GetListEntryUseCase)
    factoryOf(::GetListStatsUseCase)
    factoryOf(::ExportToMALUseCase)
    factoryOf(::ImportFromMALUseCase)
    factoryOf(::CheckInListUseCase)
    factoryOf(::ResolveImportConflictUseCase)
    factoryOf(::ResolveAllImportConflictsUseCase)

    factoryOf(::GetFavoriteMediaUseCase)
    factoryOf(::SetMediaAsFavoriteUseCase)
    factoryOf(::RemoveFavoriteUseCase)
    factoryOf(::ReorderFavoritesUseCase)

    viewModelOf(::ProfileViewModel)
    viewModelOf(::UserAnimeListViewModel)
    viewModelOf(::UserMangaListViewModel)
}
