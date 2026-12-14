package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.cleanup.DeviceUserDataCleaner
import com.yumedev.seijakulistkmp.core.cleanup.NoOpDeviceUserDataCleaner
import com.yumedev.seijakulistkmp.core.sync.CloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.core.sync.NoOpCloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.core.utils.ImageReader
import com.yumedev.seijakulistkmp.core.network.ConnectivityObserver
import com.yumedev.seijakulistkmp.core.network.JvmConnectivityObserver
import org.koin.dsl.module

actual val platformUtilsModule = module {
    single<ConnectivityObserver> { JvmConnectivityObserver() }
    single<CloudPendingWritesMonitor> { NoOpCloudPendingWritesMonitor() }
    single { ImageReader() }
    single<DeviceUserDataCleaner> { NoOpDeviceUserDataCleaner() }
}
