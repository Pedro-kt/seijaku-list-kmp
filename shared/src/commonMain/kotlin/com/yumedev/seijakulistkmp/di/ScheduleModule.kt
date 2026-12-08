package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.features.schedule.data.datasource.AiringScheduleDataSource
import com.yumedev.seijakulistkmp.features.schedule.data.datasource.AiringScheduleDataSourceImpl
import com.yumedev.seijakulistkmp.features.schedule.data.remote.NextAiringRemoteDataSource
import com.yumedev.seijakulistkmp.features.schedule.data.repository.AiringScheduleRepositoryImpl
import com.yumedev.seijakulistkmp.features.schedule.data.repository.NextAiringRepositoryImpl
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.AiringScheduleRepository
import com.yumedev.seijakulistkmp.features.schedule.domain.repository.NextAiringRepository
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.GetDayScheduleUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.GetUserAiringAnimeTodayUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.GetUserUpcomingEpisodesUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.GetWeeklyScheduleUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.ObserveNextAiringUseCase
import com.yumedev.seijakulistkmp.features.schedule.domain.usecase.RefreshNextAiringUseCase
import com.yumedev.seijakulistkmp.features.tracking.data.remote.AniListMediaLookupDataSource
import com.yumedev.seijakulistkmp.features.schedule.presentation.AiringScheduleViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val scheduleModule = module {
    singleOf(::AiringScheduleDataSourceImpl) bind AiringScheduleDataSource::class

    singleOf(::AiringScheduleRepositoryImpl) bind AiringScheduleRepository::class

    factoryOf(::GetWeeklyScheduleUseCase)
    factoryOf(::GetDayScheduleUseCase)
    factoryOf(::GetUserAiringAnimeTodayUseCase)
    single<NextAiringRemoteDataSource> { get<AniListMediaLookupDataSource>() }
    single<NextAiringRepository> { NextAiringRepositoryImpl(get(), get()) }
    factoryOf(::ObserveNextAiringUseCase)
    factoryOf(::RefreshNextAiringUseCase)
    factory { GetUserUpcomingEpisodesUseCase(get(), get()) }

    viewModelOf(::AiringScheduleViewModel)
}
