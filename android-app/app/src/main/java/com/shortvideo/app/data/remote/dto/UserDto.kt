package com.shortvideo.app.data.remote.dto

import com.shortvideo.app.domain.model.User
import kotlinx.serialization.Serializable

/** 服务端用户数据结构。 */
@Serializable
data class UserDto(
    val id: String,
    val nickname: String,
    val avatar: String? = null,
    val bio: String? = null,
    val followersCount: Long = 0,
    val followingCount: Long = 0,
    val worksCount: Long = 0,
    val token: String? = null,
)

fun UserDto.toDomain(): User = User(
    id = id,
    nickname = nickname,
    avatarUrl = avatar.orEmpty(),
    bio = bio.orEmpty(),
    followersCount = followersCount,
    followingCount = followingCount,
    worksCount = worksCount,
)
