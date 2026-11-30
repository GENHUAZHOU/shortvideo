package com.shortvideo.app.di

import com.shortvideo.app.data.repository.AuthRepositoryImpl
import com.shortvideo.app.data.repository.UserRepositoryImpl
import com.shortvideo.app.data.repository.VideoRepositoryImpl
import com.shortvideo.app.domain.repository.AuthRepository
import com.shortvideo.app.domain.repository.UserRepository
import com.shortvideo.app.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 仓库接口 -> 实现 的绑定，domain 层只依赖接口。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(impl: VideoRepositoryImpl): VideoRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
