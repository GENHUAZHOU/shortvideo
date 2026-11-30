package com.shortvideo.app.domain.model

/** 视频发布草稿：本地路径 + 标题 + 话题标签。 */
data class PublishDraft(
    val localPath: String,
    val title: String = "",
    val tags: List<String> = emptyList(),
    val coverPath: String? = null,
)
