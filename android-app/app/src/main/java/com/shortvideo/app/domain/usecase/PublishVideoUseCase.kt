package com.shortvideo.app.domain.usecase

import com.shortvideo.app.domain.model.PublishDraft
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import javax.inject.Inject

/** 发布视频（含本地草稿）。 */
class PublishVideoUseCase @Inject constructor(
    private val repository: VideoRepository,
) {
    suspend operator fun invoke(
        draft: PublishDraft,
        onProgress: (Float) -> Unit = {},
    ): Result<Video> = repository.publishVideo(draft, onProgress)
}
