package com.yumedev.seijakulistkmp.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(googleWebClientId: String, appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(
            coreModule,
            networkModule,
            platformAuthModule(googleWebClientId),
            platformNotificationModule,
            platformUtilsModule,
            analyticsModule,
            authModule,
            achievementsModule,
            homeModule,
            searchModule,
            detailModule,
            characterModule,
            settingsModule,
            trackingModule,
            scheduleModule,
            reviewModule
        )
    }
}

fun initKoin(googleWebClientId: String) = initKoin(googleWebClientId) {}