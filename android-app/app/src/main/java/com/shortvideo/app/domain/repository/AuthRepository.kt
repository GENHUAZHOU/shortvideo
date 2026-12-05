package com.shortvideo.app.domain.repository

import com.shortvideo.app.domain.model.User
import kotlinx.coroutines.flow.Flow

/** 认证仓库契约。 */
interface AuthRepository {
    suspend fun login(account: String, password: String): Result<User>
    suspend fun register(account: String, password: String, nickname: String): Result<User>
    suspend fun checkAndRefreshToken(): Boolean
    suspend fun logout()
    fun observeCurrentUser(): Flow<User?>
    suspend fun isLoggedIn(): Boolean
}
