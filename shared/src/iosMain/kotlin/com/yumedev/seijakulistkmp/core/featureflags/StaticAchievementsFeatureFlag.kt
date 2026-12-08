package com.yumedev.seijakulistkmp.core.featureflags

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StaticAchievementsFeatureFlag : AchievementsFeatureFlag {
    private val state = MutableStateFlow(true)

    override val enabled: StateFlow<Boolean> = state.asStateFlow()

    override suspend fun refresh() = Unit
}
