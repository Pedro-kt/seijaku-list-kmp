package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.achievements.data.checker.AchievementChecker
import com.yumedev.seijakulistkmp.features.achievements.data.checker.MetricsCalculator
import com.yumedev.seijakulistkmp.features.achievements.data.checker.RequirementEngine
import com.yumedev.seijakulistkmp.features.achievements.data.remote.FirestoreAchievementsDataSource
import com.yumedev.seijakulistkmp.features.achievements.data.repository.AchievementsRepositoryImpl
import com.yumedev.seijakulistkmp.features.achievements.domain.notifier.AchievementNotifier
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.CheckAchievementsUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetAchievementsUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserAchievementsWithProgressUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.GetUserLevelUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.RecalculateAchievementsUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.SaveUserAchievementToFirestoreUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.SyncAchievementsWithFirestoreUseCase
import com.yumedev.seijakulistkmp.features.achievements.domain.usecases.UnlockAchievementUseCase
import com.yumedev.seijakulistkmp.features.achievements.presentation.AchievementsViewModel
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val achievementsModule = module {

    single { get<TrackingDatabase>().achievementDao() }
    single { get<TrackingDatabase>().achievementCategoryDao() }
    single { get<TrackingDatabase>().userAchievementDao() }
    single { get<TrackingDatabase>().userLevelDao() }

    singleOf(::MetricsCalculator)
    singleOf(::RequirementEngine)
    singleOf(::AchievementChecker)
    singleOf(::AchievementNotifier)

    singleOf(::FirestoreAchievementsDataSource)

    singleOf(::AchievementsRepositoryImpl) bind AchievementsRepository::class

    singleOf(::GetAchievementsUseCase)
    singleOf(::GetUserAchievementsWithProgressUseCase)
    singleOf(::GetUserLevelUseCase)
    singleOf(::UnlockAchievementUseCase)
    singleOf(::CheckAchievementsUseCase)
    singleOf(::RecalculateAchievementsUseCase)
    singleOf(::SaveUserAchievementToFirestoreUseCase)
    singleOf(::SyncAchievementsWithFirestoreUseCase)

    viewModelOf(::AchievementsViewModel)
}
