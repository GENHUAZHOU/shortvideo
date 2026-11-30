package com.shortvideo.app.domain.model

/** 视频领域模型。 */
data class Video(
    val id: String,
    val title: String,
    val coverUrl: String,
    val videoUrl: String,
    val author: User,
    val likeCount: Long = 0,
    val commentCount: Long = 0,
    val shareCount: Long = 0,
    val isLiked: Boolean = false,
    val isFavorite: Boolean = false,
    val createdAt: Long = 0,
)
