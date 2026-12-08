package com.yumedev.seijakulistkmp.features.achievements.domain

import com.yumedev.seijakulistkmp.features.auth.domain.usecase.GetCurrentUserUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AchievementsUserIdProvider(
    private val getCurrentUser: GetCurrentUserUseCase
) {
    val userId: Flow<String> = getCurrentUser()
        .map { user -> if (user != null && !user.isAnonymous) user.uid else GUEST_USER_ID }
        .distinctUntilChanged()

    suspend fun current(): String = userId.first()

    companion object {
        const val GUEST_USER_ID = "1"
    }
}
