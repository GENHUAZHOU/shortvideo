package com.shortvideo.app.data.repository

import com.shortvideo.app.data.local.dao.VideoDao
import com.shortvideo.app.data.local.entity.toDomain
import com.shortvideo.app.data.local.entity.toEntity
import com.shortvideo.app.data.remote.ApiService
import com.shortvideo.app.data.remote.ProgressRequestBody
import com.shortvideo.app.data.remote.dto.CommentRequestDto
import com.shortvideo.app.data.remote.dto.FavoriteRequestDto
import com.shortvideo.app.data.remote.dto.LikeRequestDto
import com.shortvideo.app.data.remote.dto.PageDto
import com.shortvideo.app.data.remote.dto.toDomain
import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.domain.model.FeedPage
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.model.PublishDraft
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import com.shortvideo.app.util.VideoFileHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.IOException
import javax.inject.Inject

/** 视频数据仓库：远程接口 + Room 缓存。 */
class VideoRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val videoDao: VideoDao,
) : VideoRepository {

    override suspend fun getFeedTabs(): List<FeedTab> = withContext(Dispatchers.IO) {
        runCatching {
            val response = api.getCategories()
            require(response.code == 0) { response.message }
            val categories = response.data.orEmpty()
            categories.map { category ->
                FeedTab(
                    key = "category_${category.id}",
                    name = category.name,
                    categoryId = category.id,
                )
            } + listOf(FeedTab.FOLLOWING)
        }.getOrDefault(FeedTab.defaults)
    }

    override fun observeCachedFeed(tab: FeedTab): Flow<List<Video>> =
        videoDao.observeFeed(tab.key).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getFeed(tab: FeedTab, page: Int, pageSize: Int): FeedPage =
        withContext(Dispatchers.IO) {
            val response = api.getFeed(tab.categoryId, page, pageSize)
            require(response.code == 0) { response.message }
            val data = response.data ?: PageDto()
            val videos = data.list.map { it.toDomain() }
            if (page == 1) {
                videoDao.clearFeed(tab.key)
            }
            videoDao.upsertAll(
                videos.mapIndexed { index, video ->
                    video.toEntity(tab.key, (page - 1) * pageSize + index)
                },
            )
            FeedPage(videos = videos, page = data.page, hasMore = data.hasMore)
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
            onProgress(0f)
            var file = File(draft.localPath)
            require(file.exists()) { "视频文件不存在，请重新选择" }

            // 如果视频文件大于 10MB，使用 FFmpeg 自动压制转码，显著降低上传流量与延迟
            if (file.length() > 10 * 1024 * 1024L) {
                file = VideoFileHelper.compressVideoWithFFmpeg(file) { percent ->
                    onProgress((percent * 0.25f / 100f).coerceIn(0f, 0.25f))
                }
            }

            val fileBody = ProgressRequestBody(file.asRequestBody("video/mp4".toMediaTypeOrNull())) { uploaded ->
                onProgress((0.25f + uploaded * 0.65f).coerceIn(0.25f, 0.9f))
            }
            val videoPart = MultipartBody.Part.createFormData("file", file.name, fileBody)
            val titleBody = draft.title.toRequestBody("text/plain".toMediaTypeOrNull())
            val descriptionBody = draft.tags
                .joinToString(" ") { "#$it" }
                .takeIf { it.isNotBlank() }
                ?.toRequestBody("text/plain".toMediaTypeOrNull())

            val uploadResponse = api.uploadVideo(videoPart, titleBody, descriptionBody)
            if (uploadResponse.code != 0) {
                throw IOException(uploadResponse.message.ifBlank { "视频上传失败" })
            }
            val videoId = requireNotNull(uploadResponse.data) { "视频上传失败：未返回视频 ID" }
            onProgress(0.95f)

            val publishResponse = api.publishVideo(videoId)
            if (publishResponse.code != 0) {
                throw IOException(publishResponse.message.ifBlank { "提交发布失败" })
            }
            onProgress(1f)

            Video(
                id = videoId.toString(),
                title = draft.title,
                coverUrl = "",
                videoUrl = "",
                author = User(id = "me", nickname = "我", avatarUrl = ""),
            )
        }
    }
}
