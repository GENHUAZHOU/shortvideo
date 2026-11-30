package com.shortvideo.app.data.remote.dto

import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import kotlinx.serialization.Serializable

/** 服务端视频数据结构。 */
@Serializable
data class VideoDto(
    val id: String,
    val title: String,
    val coverUrl: String? = null,
    val videoUrl: String,
    val author: UserDto? = null,
    val likeCount: Long = 0,
    val commentCount: Long = 0,
    val shareCount: Long = 0,
    val liked: Boolean = false,
    val favorited: Boolean = false,
    val createdAt: Long = 0,
)

fun VideoDto.toDomain(): Video = Video(
    id = id,
    title = title,
    coverUrl = coverUrl.orEmpty(),
    videoUrl = videoUrl,
    author = author?.toDomain() ?: User(id = "unknown", nickname = "未知用户", avatarUrl = ""),
    likeCount = likeCount,
    commentCount = commentCount,
    shareCount = shareCount,
    isLiked = liked,
    isFavorite = favorited,
    createdAt = createdAt,
)
