package com.shortvideo.app.data.repository

import com.shortvideo.app.data.datastore.UserPreferences
import com.shortvideo.app.data.local.dao.UserDao
import com.shortvideo.app.data.local.entity.toDomain
import com.shortvideo.app.data.local.entity.toEntity
import com.shortvideo.app.data.remote.ApiService
import com.shortvideo.app.data.remote.dto.LoginRequestDto
import com.shortvideo.app.data.remote.dto.RefreshTokenRequestDto
import com.shortvideo.app.data.remote.dto.RegisterRequestDto
import com.shortvideo.app.data.remote.dto.toDomain
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** 认证仓库：远程登录/注册 + DataStore 保存会话。 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences,
    private val userDao: UserDao,
) : AuthRepository {

    override suspend fun login(account: String, password: String): Result<User> = runCatching {
        val response = api.login(LoginRequestDto(account, password))
        if (response.code != 0) {
            throw IllegalStateException(response.message.ifBlank { "登录失败" })
        }
        val dto = requireNotNull(response.data) { "登录响应为空" }
        val user = requireNotNull(dto.userInfo?.toDomain()) { "登录响应缺少用户信息" }
        prefs.saveSession(dto.accessToken, dto.refreshToken, user.id)
        userDao.upsert(user.toEntity())
        user
    }

    override suspend fun register(
        account: String,
        password: String,
        nickname: String,
    ): Result<User> = runCatching {
        val response = api.register(RegisterRequestDto(account, password, nickname))
        val dto = requireNotNull(response.data) { response.message.ifBlank { "注册失败" } }
        val user = dto.toDomain()
        prefs.saveSession(dto.token.orEmpty(), null, user.id)
        userDao.upsert(user.toEntity())
        user
    }

    override suspend fun checkAndRefreshToken(): Boolean = withContext(Dispatchers.IO) {
        val refreshToken = prefs.currentRefreshToken.first().orEmpty()
        val accessToken = prefs.currentToken.first().orEmpty()

        if (refreshToken.isBlank() && accessToken.isBlank()) {
            return@withContext false
        }

        val tokenToSend = refreshToken.ifBlank { accessToken }
        val authHeader = if (tokenToSend.startsWith("Bearer ")) tokenToSend else "Bearer $tokenToSend"

        val response = runCatching {
            api.refreshToken(
                authorization = authHeader,
                request = RefreshTokenRequestDto(refreshToken = tokenToSend),
            )
        }.getOrNull()

        if (response != null && response.code == 0 && response.data != null) {
            val dto = response.data
            val user = dto.userInfo?.toDomain()
            val userId = user?.id ?: prefs.currentUserId.first().orEmpty()
            prefs.saveSession(dto.accessToken, dto.refreshToken ?: refreshToken, userId)
            if (user != null) {
                userDao.upsert(user.toEntity())
            }
            true
        } else {
            // 返回 2004 令牌无效 或网络异常/非 0，清除缓存为未登录状态
            prefs.clearSession()
            userDao.clearAll()
            false
        }
    }

    override suspend fun logout() {
        prefs.clearSession()
        userDao.clearAll()
    }

    override fun observeCurrentUser(): Flow<User?> =
        prefs.currentUserId.flatMapLatest { id ->
            if (id.isNullOrBlank()) {
                flowOf(null)
            } else {
                userDao.observeById(id).map { it?.toDomain() }
            }
        }

    override suspend fun isLoggedIn(): Boolean = prefs.isLoggedIn.first()
}
