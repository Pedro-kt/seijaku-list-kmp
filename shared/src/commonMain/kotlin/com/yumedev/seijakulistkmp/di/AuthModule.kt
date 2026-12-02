package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.auth.data.local.UserDataCleanupLocalDataSource
import com.yumedev.seijakulistkmp.features.auth.data.repository.UserSessionDataRepositoryImpl
import com.yumedev.seijakulistkmp.features.auth.domain.repository.AuthRepository
import com.yumedev.seijakulistkmp.features.auth.domain.repository.UserSessionDataRepository
import com.yumedev.seijakulistkmp.features.auth.domain.usecase.*
import com.yumedev.seijakulistkmp.features.auth.presentation.AuthViewModel
import com.yumedev.seijakulistkmp.features.detail.domain.usecase.SyncFavoriteEpisodesWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.profile.data.remote.FirestoreProfileDataSource
import com.yumedev.seijakulistkmp.features.profile.domain.usecase.SyncProfileWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.data.remote.FirestoreMediaListDataSource
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.DeleteMediaListEntryFromFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SaveMediaListEntryToFirestoreUseCase
import com.yumedev.seijakulistkmp.features.tracking.domain.usecase.SyncMediaListWithFirestoreUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    singleOf(::FirestoreProfileDataSource)
    singleOf(::FirestoreMediaListDataSource)

    factoryOf(::LoginWithEmailUseCase)
    factoryOf(::RegisterWithEmailUseCase)
    factoryOf(::LoginWithGoogleUseCase)
    singleOf(::UserDataCleanupLocalDataSource)
    singleOf(::UserSessionDataRepositoryImpl) bind UserSessionDataRepository::class

    factoryOf(::LogoutUseCase)
    factoryOf(::CompletePendingLogoutCleanupUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::IsAuthenticatedUseCase)
    factoryOf(::SendPasswordResetUseCase)

    factoryOf(::SyncProfileWithFirestoreUseCase)
    factoryOf(::SyncMediaListWithFirestoreUseCase)
    factoryOf(::SaveMediaListEntryToFirestoreUseCase)
    factoryOf(::DeleteMediaListEntryFromFirestoreUseCase)
    factoryOf(::SyncFavoriteEpisodesWithFirestoreUseCase)

    viewModelOf(::AuthViewModel)
}
