package com.shortvideo.app.di

import android.content.Context
import androidx.room.Room
import com.shortvideo.app.data.local.AppDatabase
import com.shortvideo.app.data.local.dao.UserDao
import com.shortvideo.app.data.local.dao.VideoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Room 本地缓存依赖。
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "shortvideo.db",
        )
            // 骨架阶段：表结构变更时直接重建，正式上线请替换为 Migration
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideVideoDao(database: AppDatabase): VideoDao = database.videoDao()

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()
}
