package com.yumedev.seijakulistkmp.core.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class JvmConnectivityObserver : ConnectivityObserver {
    override val isOnline: Flow<Boolean> = flowOf(true)
}
