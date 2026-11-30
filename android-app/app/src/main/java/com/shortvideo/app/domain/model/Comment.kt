package com.shortvideo.app.domain.model

/** 评论领域模型。 */
data class Comment(
    val id: String,
    val videoId: String,
    val author: User,
    val content: String,
    val likeCount: Long = 0,
    val createdAt: Long = 0,
)
