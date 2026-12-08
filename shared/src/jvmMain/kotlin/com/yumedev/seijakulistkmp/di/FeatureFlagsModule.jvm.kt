package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.featureflags.AchievementsFeatureFlag
import com.yumedev.seijakulistkmp.core.featureflags.StaticAchievementsFeatureFlag
import org.koin.dsl.module

actual val platformFeatureFlagsModule = module {
    single<AchievementsFeatureFlag> { StaticAchievementsFeatureFlag() }
}
