package com.yumedev.seijakulistkmp.core.notification

class IosAiringNotificationScheduler : AiringNotificationScheduler {
    override fun startPeriodicSync() {
        // TODO: Implement iOS notification scheduling
    }

    override fun cancelAll() {
        // TODO: Implement iOS notification cancellation
    }

    override suspend fun cancelScheduledEpisodeAlarms() = Unit
}
