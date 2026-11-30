package com.shortvideo.app.domain.model

/** 用户领域模型。 */
data class User(
    val id: String,
    val nickname: String,
    val avatarUrl: String,
    val bio: String = "",
    val followersCount: Long = 0,
    val followingCount: Long = 0,
    val worksCount: Long = 0,
)
