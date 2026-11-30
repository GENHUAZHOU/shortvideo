package com.shortvideo.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shortvideo.app.domain.model.Video

/** 视频流本地缓存表。 */
@Entity(tableName = "cached_videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val coverUrl: String,
    val videoUrl: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val likeCount: Long,
    val commentCount: Long,
    val isLiked: Boolean,
    val isFavorite: Boolean,
    val feedType: String,
    val sortKey: Int,
)

fun Video.toEntity(feedType: String, sortKey: Int): VideoEntity = VideoEntity(
    id = id,
    title = title,
    coverUrl = coverUrl,
    videoUrl = videoUrl,
    authorId = author.id,
    authorName = author.nickname,
    authorAvatar = author.avatarUrl,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isFavorite = isFavorite,
    feedType = feedType,
    sortKey = sortKey,
)

fun VideoEntity.toDomain(): Video = Video(
    id = id,
    title = title,
    coverUrl = coverUrl,
    videoUrl = videoUrl,
    author = com.shortvideo.app.domain.model.User(
        id = authorId,
        nickname = authorName,
        avatarUrl = authorAvatar,
    ),
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isFavorite = isFavorite,
)
