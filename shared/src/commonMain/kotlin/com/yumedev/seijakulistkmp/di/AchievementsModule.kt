package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsLocalStore
import com.yumedev.seijakulistkmp.features.achievements.data.local.AchievementsWriteLock
import com.yumedev.seijakulistkmp.features.achievements.data.remote.AchievementsCloudSync
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.repository.AchievementsRepositoryImpl
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsEvaluator
import com.yumedev.seijakulistkmp.features.achievements.domain.AchievementsUserIdProvider
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.AchievementsBootstrapUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetAchievementsUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserAchievementsWithProgressUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserLevelUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.SyncAchievementsWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.achievements.presentation.AchievementsViewModel
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val achievementsModule = module {
    includes(platformFeatureFlagsModule)

    single { get<TrackingDatabase>().achievementDao() }
    single { get<TrackingDatabase>().achievementCategoryDao() }
    single { get<TrackingDatabase>().userAchievementDao() }
    single { get<TrackingDatabase>().userLevelDao() }

    singleOf(::MetricsCalculator)
    singleOf(::RequirementEngine)
    singleOf(::AchievementsWriteLock)
    singleOf(::AchievementsLocalStore)
    singleOf(::AchievementsUserIdProvider)

    singleOf(::FirestoreAchievementsDataSource)
    singleOf(::AchievementsCloudSync)
    singleOf(::AchievementsEvaluator)

    singleOf(::AchievementsRepositoryImpl) bind AchievementsRepository::class

    singleOf(::GetAchievementsUseCase)
    singleOf(::GetUserAchievementsWithProgressUseCase)
    singleOf(::GetUserLevelUseCase)
    singleOf(::AchievementsBootstrapUseCase)
    singleOf(::SyncAchievementsWithFirestoreUseCase)

    viewModelOf(::AchievementsViewModel)
}
