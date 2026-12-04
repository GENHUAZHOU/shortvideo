package com.shortvideo.app.domain.repository

import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.domain.model.FeedPage
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.model.PublishDraft
import com.shortvideo.app.domain.model.Video
import kotlinx.coroutines.flow.Flow

/** 视频相关仓库契约，供 domain 与 presentation 层依赖。 */
interface VideoRepository {
    /** 从服务端加载首页 Tab 配置，失败时由调用方回退到默认值。 */
    suspend fun getFeedTabs(): List<FeedTab>
    suspend fun getFeed(tab: FeedTab, page: Int, pageSize: Int): FeedPage
    fun observeCachedFeed(tab: FeedTab): Flow<List<Video>>
    suspend fun getVideoDetail(id: String): Video?
    suspend fun likeVideo(id: String, liked: Boolean): Result<Unit>
    suspend fun favoriteVideo(id: String, favorited: Boolean): Result<Unit>
    suspend fun getComments(videoId: String, page: Int): List<Comment>
    suspend fun postComment(videoId: String, content: String): Result<Comment>
    suspend fun searchVideos(keyword: String, page: Int): List<Video>
    suspend fun publishVideo(draft: PublishDraft, onProgress: (Float) -> Unit): Result<Video>
}
