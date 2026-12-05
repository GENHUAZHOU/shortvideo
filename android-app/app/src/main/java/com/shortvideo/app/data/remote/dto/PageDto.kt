package com.shortvideo.app.data.remote.dto

import kotlinx.serialization.Serializable

/** 统一分页结构。 */
@Serializable
data class PageDto<T>(
    val list: List<T> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
)

/** 统一接口包裹结构（code = 0 表示成功）。 */
@Serializable
data class ApiResponse<T>(
    val code: Int = 0,
    val message: String = "",
    val data: T? = null,
    val timestamp: Long? = null,
)

@Serializable
data class LoginRequestDto(val username: String, val password: String)

@Serializable
data class RefreshTokenRequestDto(val refreshToken: String = "")

@Serializable
data class RegisterRequestDto(
    val account: String,
    val password: String,
    val nickname: String,
)

@Serializable
data class LikeRequestDto(val liked: Boolean)

@Serializable
data class FavoriteRequestDto(val favorited: Boolean)

@Serializable
data class CommentRequestDto(val content: String)

@Serializable
data class FollowRequestDto(val follow: Boolean)
