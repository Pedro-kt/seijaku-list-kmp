package com.yumedev.seijakulistkmp.features.auth.domain.repository

interface CloudUserDataRestorer {
    suspend fun restore(): Boolean
}
