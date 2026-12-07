package com.shortvideo.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.shortvideo.app.domain.model.User

/** 用户资料缓存表。 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val avatarUrl: String,
    val bio: String,
    val followersCount: Long,
    val followingCount: Long,
    val worksCount: Long,
)

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        nickname = nickname,
        avatarUrl = avatarUrl,
        bio = bio,
        followersCount = followersCount,
        followingCount = followingCount,
        worksCount = worksCount,
    )
}

fun UserEntity.toDomain(): User = User(
    id = id,
    nickname = nickname,
    avatarUrl = avatarUrl,
    bio = bio,
    followersCount = followersCount,
    followingCount = followingCount,
    worksCount = worksCount,
)
