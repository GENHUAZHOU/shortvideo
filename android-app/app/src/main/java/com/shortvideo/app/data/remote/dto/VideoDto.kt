package com.shortvideo.app.data.remote.dto

import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 服务端视频数据结构，字段与后端 Video 实体对齐。
 * 后端返回 Result<FeedPage<Video>>，其中 Video 的关键字段为 playUrl / creatorName / creatorAvatar。
 */
@Serializable
data class VideoDto(
    val id: Long,
    val creatorId: Long? = null,
    val title: String = "",
    val coverUrl: String? = null,
    @SerialName("playUrl") val videoUrl: String? = null,
    val creatorName: String? = null,
    val creatorAvatar: String? = null,
    val likeCount: Long = 0,
    val commentCount: Long = 0,
    val shareCount: Long = 0,
    val viewCount: Long = 0,
    val duration: Int = 0,
    val createdAt: String? = null,
)

fun VideoDto.toDomain(): Video = Video(
    id = id.toString(),
    title = title,
    coverUrl = coverUrl.orEmpty(),
    videoUrl = videoUrl.orEmpty(),
    author = User(
        id = creatorId?.toString().orEmpty().ifBlank { "unknown" },
        nickname = creatorName?.takeIf { it.isNotBlank() } ?: "未知用户",
        avatarUrl = creatorAvatar.orEmpty(),
    ),
    likeCount = likeCount,
    commentCount = commentCount,
    shareCount = shareCount,
    isLiked = false,
    isFavorite = false,
    createdAt = 0,
)
