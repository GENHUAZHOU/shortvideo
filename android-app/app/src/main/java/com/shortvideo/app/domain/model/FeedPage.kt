package com.shortvideo.app.domain.model

/** 信息流分页结果。 */
data class FeedPage(
    val videos: List<Video>,
    val page: Int,
    val hasMore: Boolean,
)
