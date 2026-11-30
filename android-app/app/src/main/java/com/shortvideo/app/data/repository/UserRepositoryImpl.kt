package com.shortvideo.app.data.repository

import com.shortvideo.app.data.local.dao.UserDao
import com.shortvideo.app.data.local.entity.toDomain
import com.shortvideo.app.data.local.entity.toEntity
import com.shortvideo.app.data.remote.ApiService
import com.shortvideo.app.data.remote.dto.FollowRequestDto
import com.shortvideo.app.data.remote.dto.toDomain
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** 用户资料仓库：网络优先、Room 缓存兜底。 */
class UserRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val userDao: UserDao,
) : UserRepository {

    override suspend fun getUser(userId: String): User? = withContext(Dispatchers.IO) {
        val cached = userDao.findById(userId)?.toDomain()
        val remote = runCatching { api.getUser(userId).toDomain() }.getOrNull()
        if (remote != null) {
            userDao.upsert(remote.toEntity())
        }
        remote ?: cached
    }

    override suspend fun getUserWorks(userId: String, type: String, page: Int): List<Video> =
        withContext(Dispatchers.IO) {
            api.getUserWorks(userId, type, page).list.map { it.toDomain() }
        }

    override suspend fun followUser(userId: String, follow: Boolean): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val response = api.followUser(userId, FollowRequestDto(follow))
            require(response.code == 0) { response.message }
        }
    }
}
