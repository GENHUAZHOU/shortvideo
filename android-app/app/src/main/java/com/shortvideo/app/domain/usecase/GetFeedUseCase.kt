package com.shortvideo.app.domain.usecase

import com.shortvideo.app.domain.model.FeedPage
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.repository.VideoRepository
import javax.inject.Inject

/** 获取推荐 / 关注视频流。 */
class GetFeedUseCase @Inject constructor(
    private val repository: VideoRepository,
) {
    suspend operator fun invoke(
        tab: FeedTab,
        page: Int = 1,
        pageSize: Int = 10,
    ): FeedPage = repository.getFeed(tab, page, pageSize)
}
