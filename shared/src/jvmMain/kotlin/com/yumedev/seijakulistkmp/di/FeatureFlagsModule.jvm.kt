package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.featureflags.StaticAchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.review.InAppReviewFeatureFlag
import com.yumedev.seijakulistkmp.core.review.StaticInAppReviewFeatureFlag
import org.koin.dsl.module

actual val platformFeatureFlagsModule = module {
    single<AchievementsFeatureFlag> { StaticAchievementsFeatureFlag() }
    single<InAppReviewFeatureFlag> { StaticInAppReviewFeatureFlag(enabled = false) }
}
