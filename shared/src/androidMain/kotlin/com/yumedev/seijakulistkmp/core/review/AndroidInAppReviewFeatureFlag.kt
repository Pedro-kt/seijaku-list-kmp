package com.yumedev.seijakulistkmp.core.review

import com.google.firebase.remoteconfig.FirebaseRemoteConfig

class AndroidInAppReviewFeatureFlag : InAppReviewFeatureFlag {

    private val remoteConfig: FirebaseRemoteConfig? = runCatching { FirebaseRemoteConfig.getInstance() }.getOrNull()

    override fun isEnabled(): Boolean {
        val config = remoteConfig ?: return true
        val value = config.getValue(InAppReviewFeatureFlag.REMOTE_KEY)
        return if (value.source == FirebaseRemoteConfig.VALUE_SOURCE_STATIC) true else value.asBoolean()
    }
}
