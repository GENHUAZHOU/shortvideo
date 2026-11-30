package com.shortvideo.app.data.remote.dto

import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.domain.model.User
import kotlinx.serialization.Serializable

/** 服务端评论数据结构。 */
@Serializable
data class CommentDto(
    val id: String,
    val videoId: String,
    val author: UserDto? = null,
    val content: String,
    val likeCount: Long = 0,
    val createdAt: Long = 0,
)

fun CommentDto.toDomain(): Comment = Comment(
    id = id,
    videoId = videoId,
    author = author?.toDomain() ?: User(id = "unknown", nickname = "未知用户", avatarUrl = ""),
    content = content,
    likeCount = likeCount,
    createdAt = createdAt,
)
