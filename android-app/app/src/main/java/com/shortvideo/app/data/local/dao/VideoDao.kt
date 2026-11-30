package com.shortvideo.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.shortvideo.app.data.local.entity.VideoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {

    @Query("SELECT * FROM cached_videos WHERE feedType = :feedType ORDER BY sortKey ASC")
    fun observeFeed(feedType: String): Flow<List<VideoEntity>>

    @Query("SELECT * FROM cached_videos WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): VideoEntity?

    @Upsert
    suspend fun upsertAll(videos: List<VideoEntity>)

    @Query("DELETE FROM cached_videos WHERE feedType = :feedType")
    suspend fun clearFeed(feedType: String)
}
