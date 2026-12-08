package com.yumedev.seijakulistkmp.core.featureflags

import kotlinx.coroutines.flow.StateFlow

interface AchievementsFeatureFlag {
    val enabled: StateFlow<Boolean>

    suspend fun refresh()

    companion object {
        const val REMOTE_KEY = "achievements_enabled"
    }
}
