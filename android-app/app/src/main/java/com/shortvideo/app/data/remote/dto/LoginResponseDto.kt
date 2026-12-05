package com.shortvideo.app.data.remote.dto

import com.shortvideo.app.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class LoginUserDto(
    val userId: Long,
    val username: String,
    val nickname: String? = null,
    val avatar: String? = null,
    val status: Int? = null,
    val roles: List<String> = emptyList(),
    val permissions: List<String> = emptyList(),
)

fun LoginUserDto.toDomain(): User = User(
    id = userId.toString(),
    nickname = nickname?.takeIf { it.isNotBlank() } ?: username,
    avatarUrl = avatar.orEmpty(),
)

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String? = null,
    val tokenType: String = "Bearer",
    val expiresIn: Long = 0,
    val userInfo: LoginUserDto? = null,
)
