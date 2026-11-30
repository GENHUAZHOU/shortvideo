package com.shortvideo.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.shortvideo.app.data.local.dao.UserDao
import com.shortvideo.app.data.local.dao.VideoDao
import com.shortvideo.app.data.local.entity.UserEntity
import com.shortvideo.app.data.local.entity.VideoEntity

/**
 * Room 数据库骨架，当前缓存视频流与用户资料。
 */
@Database(
    entities = [VideoEntity::class, UserEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoDao(): VideoDao
    abstract fun userDao(): UserDao
}
