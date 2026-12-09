package com.yumedev.seijakulistkmp.core.review

import com.russhwolf.settings.Settings

class SettingsReviewPromptStore(
    private val settings: Settings
) : ReviewPromptStore {

    private var launchRecorded = false

    override fun read(): ReviewPromptState = ReviewPromptState(
        firstLaunchMillis = settings.getLongOrNull(KEY_FIRST_LAUNCH),
        launchCount = settings.getInt(KEY_LAUNCH_COUNT, 0),
        lastPromptMillis = settings.getLongOrNull(KEY_LAST_PROMPT)
    )

    override fun recordLaunch(nowMillis: Long) {
        if (launchRecorded) return
        launchRecorded = true
        if (settings.getLongOrNull(KEY_FIRST_LAUNCH) == null) {
            settings.putLong(KEY_FIRST_LAUNCH, nowMillis)
        }
        settings.putInt(KEY_LAUNCH_COUNT, settings.getInt(KEY_LAUNCH_COUNT, 0) + 1)
    }

    override fun markPrompted(nowMillis: Long) {
        settings.putLong(KEY_LAST_PROMPT, nowMillis)
    }

    companion object {
        const val KEY_FIRST_LAUNCH = "review_first_launch_millis"
        const val KEY_LAUNCH_COUNT = "review_launch_count"
        const val KEY_LAST_PROMPT = "review_last_prompt_millis"
    }
}
