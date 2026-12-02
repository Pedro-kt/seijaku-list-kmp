package com.yumedev.seijakulistkmp.core.sync

class NoOpCloudPendingWritesMonitor : CloudPendingWritesMonitor {
    override suspend fun awaitPendingWrites() = Unit
}
