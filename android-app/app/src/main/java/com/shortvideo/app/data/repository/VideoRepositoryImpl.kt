package com.shortvideo.app.data.repository

import com.shortvideo.app.data.local.dao.VideoDao
import com.shortvideo.app.data.local.entity.toDomain
import com.shortvideo.app.data.local.entity.toEntity
import com.shortvideo.app.data.remote.ApiService
import com.shortvideo.app.data.remote.dto.CommentRequestDto
import com.shortvideo.app.data.remote.dto.FavoriteRequestDto
import com.shortvideo.app.data.remote.dto.LikeRequestDto
import com.shortvideo.app.data.remote.dto.toDomain
import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.model.PublishDraft
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject

/** 视频数据仓库：远程接口 + Room 缓存。 */
class VideoRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val videoDao: VideoDao,
) : VideoRepository {

    override fun observeCachedFeed(tab: FeedTab): Flow<List<Video>> =
        videoDao.observeFeed(tab.name).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getFeed(tab: FeedTab, page: Int, pageSize: Int): List<Video> =
        withContext(Dispatchers.IO) {
            val videos = api.getFeed(tab.name.lowercase(), page, pageSize).list.map { it.toDomain() }
            if (page == 1) {
                videoDao.clearFeed(tab.name)
            }
            videoDao.upsertAll(
                videos.mapIndexed { index, video ->
                    video.toEntity(tab.name, (page - 1) * pageSize + index)
                },
            )
            videos
        }

    override suspend fun getVideoDetail(id: String): Video? = withContext(Dispatchers.IO) {
        runCatching { api.getVideo(id).toDomain() }.getOrNull()
            ?: videoDao.findById(id)?.toDomain()
    }

    override suspend fun likeVideo(id: String, liked: Boolean): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val response = api.likeVideo(id, LikeRequestDto(liked))
            require(response.code == 0) { response.message }
            videoDao.findById(id)?.let { cached ->
                videoDao.upsertAll(listOf(cached.copy(isLiked = liked)))
            }
        }
    }

    override suspend fun favoriteVideo(id: String, favorited: Boolean): Result<Unit> = runCatching {
        withContext(Dispatchers.IO) {
            val response = api.favoriteVideo(id, FavoriteRequestDto(favorited))
            require(response.code == 0) { response.message }
            videoDao.findById(id)?.let { cached ->
                videoDao.upsertAll(listOf(cached.copy(isFavorite = favorited)))
            }
        }
    }

    override suspend fun getComments(videoId: String, page: Int): List<Comment> =
        withContext(Dispatchers.IO) {
            api.getComments(videoId, page).list.map { it.toDomain() }
        }

    override suspend fun postComment(videoId: String, content: String): Result<Comment> = runCatching {
        withContext(Dispatchers.IO) {
            api.postComment(videoId, CommentRequestDto(content)).toDomain()
        }
    }

    override suspend fun searchVideos(keyword: String, page: Int): List<Video> =
        withContext(Dispatchers.IO) {
            api.searchVideos(keyword, page).list.map { it.toDomain() }
        }

    override suspend fun publishVideo(
        draft: PublishDraft,
        onProgress: (Float) -> Unit,
    ): Result<Video> = runCatching {
        withContext(Dispatchers.IO) {
            // 骨架阶段使用 MultipartBody.Part 上传；真实进度回调需自定义 RequestBody 写入监听
            onProgress(0f)
            val file = File(draft.localPath)
            val videoPart = MultipartBody.Part.createFormData(
                "video",
                file.name,
                file.asRequestBody("video/*".toMediaTypeOrNull()),
            )
            val titleBody = draft.title.toRequestBody("text/plain".toMediaTypeOrNull())
            val tagsBody = draft.tags.joinToString(",")
                .toRequestBody("text/plain".toMediaTypeOrNull())
            val result = api.publishVideo(videoPart, titleBody, tagsBody).toDomain()
            onProgress(1f)
            result
        }
    }
}
