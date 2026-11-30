package com.shortvideo.app.domain.repository

import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video

/** 用户资料仓库契约。 */
interface UserRepository {
    suspend fun getUser(userId: String): User?
    suspend fun getUserWorks(userId: String, type: String, page: Int): List<Video>
    suspend fun followUser(userId: String, follow: Boolean): Result<Unit>
}
