package com.yumedev.seijakulistkmp.core.sync

interface CloudPendingWritesMonitor {
    suspend fun awaitPendingWrites()
}
