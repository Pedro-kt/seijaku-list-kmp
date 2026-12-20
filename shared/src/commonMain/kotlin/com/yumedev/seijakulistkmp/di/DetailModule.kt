package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.detail.data.local.MediaDetailLocalDataSource
import com.yumedev.seijakulistkmp.features.detail.data.local.RoomMediaDetailLocalDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.ApolloMediaDetailRemoteDataSource
import com.yumedev.seijakulistkmp.core.common.ApplicationScope
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import com.yumedev.seijakulistkmp.features.detail.data.remote.FavoriteMediaRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.FirestoreFavoriteEpisodeDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.FirestoreFavoriteMediaDataSource
import com.yumedev.seijakulistkmp.features.detail.data.remote.MediaDetailRemoteDataSource
import com.yumedev.seijakulistkmp.features.detail.data.repository.FavoriteMediaRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.data.repository.FavoriteEpisodeRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.data.repository.MediaDetailRepositoryImpl
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteEpisodeRepository
import com.yumedev.seijakulistkmp.features.detail.domain.repository.FavoriteMediaRepository
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase
import com.yumedev.seijakulistkmp.features.detail.domain.repository.MediaDetailRepository
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.CompleteFavoriteMediaMetadataUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.DeleteFavoriteEpisodeFromFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.DeleteFavoriteEpisodeUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.GetAllFavoriteEpisodesUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.GetAnimeDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.GetMangaDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveAllFavoriteEpisodesUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteEpisodesByMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteMediaListUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveFavoriteMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ObserveMediaDetailUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SetFavoriteMediaUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SaveFavoriteEpisodeToFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteEpisodesWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteMediaWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.ToggleFavoriteEpisodeUseCase
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.UpdateFavoriteEpisodeUseCase
import com.yumedev.seijakulistkmp.features.detail.presentation.DetailViewModel
import kotlinx.coroutines.flow.first
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val detailModule = module {
    singleOf(::FirestoreFavoriteEpisodeDataSource)
    single<FavoriteMediaRemoteDataSource> { FirestoreFavoriteMediaDataSource() }

    single { get<TrackingDatabase>().mediaDetailCacheDao() }
    single { get<TrackingDatabase>().favoriteMediaDao() }

    single<MediaDetailRemoteDataSource> { ApolloMediaDetailRemoteDataSource(get()) }
    single<MediaDetailLocalDataSource> { RoomMediaDetailLocalDataSource(get(), get(), get()) }

    singleOf(::MediaDetailRepositoryImpl) bind MediaDetailRepository::class
    single<FavoriteMediaRepository> {
        val koinScope = this
        FavoriteMediaRepositoryImpl(
            dao = get(),
            remote = get(),
            currentUserId = { koinScope.getOrNull<GetCurrentUserUseCase>()?.invoke()?.first()?.uid },
            scope = get<ApplicationScope>()
        )
    }
    singleOf(::FavoriteEpisodeRepositoryImpl) bind FavoriteEpisodeRepository::class

    factoryOf(::GetAnimeDetailUseCase)
    factoryOf(::GetMangaDetailUseCase)
    factoryOf(::ObserveMediaDetailUseCase)
    factoryOf(::ObserveFavoriteMediaUseCase)
    factoryOf(::SetFavoriteMediaUseCase)
    factoryOf(::ObserveFavoriteMediaListUseCase)
    factoryOf(::SyncFavoriteMediaWithFirestoreUseCase)
    factoryOf(::CompleteFavoriteMediaMetadataUseCase)

    factoryOf(::ToggleFavoriteEpisodeUseCase)
    factoryOf(::ObserveFavoriteEpisodesByMediaUseCase)
    factoryOf(::GetAllFavoriteEpisodesUseCase)
    factoryOf(::ObserveAllFavoriteEpisodesUseCase)
    factoryOf(::UpdateFavoriteEpisodeUseCase)
    factoryOf(::DeleteFavoriteEpisodeUseCase)

    factoryOf(::SaveFavoriteEpisodeToFirestoreUseCase)
    factoryOf(::DeleteFavoriteEpisodeFromFirestoreUseCase)
    factoryOf(::SyncFavoriteEpisodesWithFirestoreUseCase)

    viewModelOf(::DetailViewModel)
}
