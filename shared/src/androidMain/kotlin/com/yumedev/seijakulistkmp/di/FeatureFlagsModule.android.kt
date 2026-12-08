package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.featureflags.AndroidAchievementsFeatureFlag
import org.koin.dsl.module

actual val platformFeatureFlagsModule = module {
    single<AchievementsFeatureFlag> { AndroidAchievementsFeatureFlag() }
}
