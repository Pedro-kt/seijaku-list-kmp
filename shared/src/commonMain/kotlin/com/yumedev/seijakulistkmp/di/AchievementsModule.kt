package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.achievements.data.repository.AchievementsRepositoryImpl
import com.yumedev.seijakulistkmp.features.achievements.domain.repository.AchievementsRepository
import com.yumedev.seijakulistkmp.features.tracking.data.local.TrackingDatabase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val achievementsModule = module {

    single { get<TrackingDatabase>().achievementDao() }
    single { get<TrackingDatabase>().achievementCategoryDao() }
    single { get<TrackingDatabase>().userAchievementDao() }
    single { get<TrackingDatabase>().userLevelDao() }

    singleOf(::AchievementsRepositoryImpl) bind AchievementsRepository::class
}
