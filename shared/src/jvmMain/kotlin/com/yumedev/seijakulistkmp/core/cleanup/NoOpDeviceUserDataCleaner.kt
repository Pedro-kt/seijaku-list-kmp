package com.yumedev.seijakulistkmp.core.cleanup

class NoOpDeviceUserDataCleaner : DeviceUserDataCleaner {
    override suspend fun clear() = Unit
}
