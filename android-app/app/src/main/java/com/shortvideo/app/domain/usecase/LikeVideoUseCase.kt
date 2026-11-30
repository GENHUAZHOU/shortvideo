package com.shortvideo.app.domain.usecase

import com.shortvideo.app.domain.repository.VideoRepository
import javax.inject.Inject

/** 点赞 / 取消点赞。 */
class LikeVideoUseCase @Inject constructor(
    private val repository: VideoRepository,
) {
    suspend operator fun invoke(videoId: String, liked: Boolean): Result<Unit> =
        repository.likeVideo(videoId, liked)
}
