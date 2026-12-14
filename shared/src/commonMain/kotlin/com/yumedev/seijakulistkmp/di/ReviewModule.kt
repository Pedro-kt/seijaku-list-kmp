package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.review.MarkReviewPromptedUseCase
import com.yumedev.seijakulistkmp.core.review.RecordAppLaunchUseCase
import com.yumedev.seijakulistkmp.core.review.RequestReviewIfEligibleUseCase
import com.yumedev.seijakulistkmp.core.review.ReviewPromptStore
import com.yumedev.seijakulistkmp.core.review.ReviewRequests
import com.yumedev.seijakulistkmp.core.review.SettingsReviewPromptStore
import org.koin.dsl.module

val reviewModule = module {
    single { ReviewRequests() }
    single<ReviewPromptStore> { SettingsReviewPromptStore(settings = get()) }
    factory { RequestReviewIfEligibleUseCase(store = get(), featureFlag = get(), requests = get()) }
    factory { RecordAppLaunchUseCase(store = get()) }
    factory { MarkReviewPromptedUseCase(store = get()) }
}
