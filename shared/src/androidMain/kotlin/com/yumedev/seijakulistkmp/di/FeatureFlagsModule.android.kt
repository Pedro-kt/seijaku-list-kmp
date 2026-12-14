package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.featureflags.AndroidAchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.review.InAppReviewFeatureFlag
import com.yumedev.seijakulistkmp.core.review.AndroidInAppReviewFeatureFlag
import org.koin.dsl.module

actual val platformFeatureFlagsModule = module {
    single<AchievementsFeatureFlag> { AndroidAchievementsFeatureFlag() }
    single<InAppReviewFeatureFlag> { AndroidInAppReviewFeatureFlag() }
}
