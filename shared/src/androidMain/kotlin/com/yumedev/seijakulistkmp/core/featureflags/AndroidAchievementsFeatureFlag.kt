package com.yumedev.seijakulistkmp.core.featureflags

import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidAchievementsFeatureFlag : AchievementsFeatureFlag {

    private val remoteConfig: FirebaseRemoteConfig? = runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()

    private val state = MutableStateFlow(readValue())

    override val enabled: StateFlow<Boolean> = state.asStateFlow()

    init {
        remoteConfig?.let { config ->
            config.setConfigSettingsAsync(
                FirebaseRemoteConfigSettings.Builder()
                    .setMinimumFetchIntervalInSeconds(MINIMUM_FETCH_INTERVAL_SECONDS)
                    .build()
            )
            config.setDefaultsAsync(mapOf<String, Any>(AchievementsFeatureFlag.REMOTE_KEY to true))
            config.addOnConfigUpdateListener(object : ConfigUpdateListener {
                override fun onUpdate(configUpdate: ConfigUpdate) {
                    if (AchievementsFeatureFlag.REMOTE_KEY in configUpdate.updatedKeys) {
                        config.activate().addOnCompleteListener { state.value = readValue() }
                    }
                }

                override fun onError(error: FirebaseRemoteConfigException) = Unit
            })
        }
    }

    override suspend fun refresh() {
        val config = remoteConfig ?: return
        suspendCancellableCoroutine { continuation ->
            config.fetchAndActivate().addOnCompleteListener {
                if (continuation.isActive) continuation.resume(Unit)
            }
        }
        state.value = readValue()
    }

    private fun readValue(): Boolean {
        val config = remoteConfig ?: return true
        val value = config.getValue(AchievementsFeatureFlag.REMOTE_KEY)
        if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) return true
        return value.asBoolean()
    }

    private companion object {
        const val MINIMUM_FETCH_INTERVAL_SECONDS = 3600L
    }
}
