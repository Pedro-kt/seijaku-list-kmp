package com.yumedev.seijakulistkmp.features.achievements.data.local

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AchievementsWriteLock {
    @PublishedApi
    internal val mutex = Mutex()

    suspend inline fun <T> withLock(action: () -> T): T = mutex.withLock(action = action)
}
