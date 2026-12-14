package com.yumedev.seijakulistkmp.di

import com.yumedev.seijakulistkmp.core.cleanup.AndroidDeviceUserDataCleaner
import com.yumedev.seijakulistkmp.core.cleanup.DeviceUserDataCleaner
import com.yumedev.seijakulistkmp.core.sync.CloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.core.sync.AndroidCloudPendingWritesMonitor
import com.yumedev.seijakulistkmp.core.utils.ImageReader
import com.yumedev.seijakulistkmp.core.network.ConnectivityObserver
import com.yumedev.seijakulistkmp.core.network.AndroidConnectivityObserver
import org.koin.dsl.module

actual val platformUtilsModule = module {
    single<ConnectivityObserver> { AndroidConnectivityObserver(get()) }
    single<CloudPendingWritesMonitor> { AndroidCloudPendingWritesMonitor() }
    single { ImageReader(get()) }
    single<DeviceUserDataCleaner> { AndroidDeviceUserDataCleaner(get()) }
}
