package com.shortvideo.app.presentation.feed

import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import com.shortvideo.app.domain.usecase.GetFeedUseCase
import com.shortvideo.app.domain.usecase.LikeVideoUseCase
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeedUiState(
    val tabs: List<FeedTab> = FeedTab.defaults,
    val tab: FeedTab = FeedTab.RECOMMEND,
    val videos: List<Video> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = true,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
) : UiState<List<Video>>

sealed interface FeedEvent : UiEvent {
    data class SelectTab(val tab: FeedTab) : FeedEvent
    data object Refresh : FeedEvent
    data object LoadMore : FeedEvent
    data class ToggleLike(val video: Video) : FeedEvent
    data class ToggleFavorite(val video: Video) : FeedEvent
    data class OpenComments(val videoId: String) : FeedEvent
    data class Share(val video: Video) : FeedEvent
}

sealed interface FeedEffect : UiEffect {
    data class OpenComments(val videoId: String) : FeedEffect
    data class ShowMessage(val text: String) : FeedEffect
}

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getFeedUseCase: GetFeedUseCase,
    private val likeVideoUseCase: LikeVideoUseCase,
    private val repository: VideoRepository,
) : BaseViewModel<FeedUiState, FeedEvent, FeedEffect>(FeedUiState()) {

    init {
        loadTabs()
    }

    private fun loadTabs() {
        viewModelScope.launch {
            val tabs = runCatching { repository.getFeedTabs() }.getOrDefault(FeedTab.defaults)
            setState { copy(tabs = tabs) }
            val initial = tabs.firstOrNull { it.categoryId != null }
                ?: tabs.firstOrNull { it.key == "recommend" }
                ?: tabs.first()
            loadFeed(initial)
        }
    }

    override fun onEvent(event: FeedEvent) {
        when (event) {
            is FeedEvent.SelectTab -> loadFeed(event.tab)
            FeedEvent.Refresh -> loadFeed(uiState.value.tab)
            FeedEvent.LoadMore -> loadMore()
            is FeedEvent.ToggleLike -> toggleLike(event.video)
            is FeedEvent.ToggleFavorite -> toggleFavorite(event.video)
            is FeedEvent.OpenComments -> sendEffect(FeedEffect.OpenComments(event.videoId))
            is FeedEvent.Share -> sendEffect(FeedEffect.ShowMessage("分享链接已复制"))
        }
    }

    private fun loadFeed(tab: FeedTab) {
        setState { copy(tab = tab, page = 1, hasMore = true, isLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { getFeedUseCase(tab, 1) }
                .onSuccess { page ->
                    setState {
                        copy(
                            videos = page.videos,
                            page = page.page,
                            hasMore = page.hasMore,
                            isLoading = false,
                        )
                    }
                }
                .onFailure { error ->
                    setState {
                        copy(isLoading = false, error = error.message ?: "视频流加载失败")
                    }
                }
        }
    }

    private fun loadMore() {
        val state = uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        setState { copy(isLoadingMore = true) }
        viewModelScope.launch {
            runCatching { getFeedUseCase(state.tab, state.page + 1) }
                .onSuccess { page ->
                    setState {
                        copy(
                            videos = videos + page.videos,
                            page = page.page,
                            hasMore = page.hasMore,
                            isLoadingMore = false,
                        )
                    }
                }
                .onFailure {
                    setState { copy(isLoadingMore = false) }
                }
        }
    }

    private fun toggleLike(video: Video) {
        val liked = !video.isLiked
        setState {
            copy(
                videos = videos.map { item ->
                    if (item.id == video.id) {
                        item.copy(isLiked = liked, likeCount = item.likeCount + if (liked) 1L else -1L)
                    } else {
                        item
                    }
                },
            )
        }
        viewModelScope.launch {
            likeVideoUseCase(video.id, liked).onFailure {
                sendEffect(FeedEffect.ShowMessage("点赞失败，请重试"))
            }
        }
    }

    private fun toggleFavorite(video: Video) {
        val favorited = !video.isFavorite
        setState {
            copy(
                videos = videos.map { item ->
                    if (item.id == video.id) item.copy(isFavorite = favorited) else item
                },
            )
        }
        viewModelScope.launch {
            repository.favoriteVideo(video.id, favorited).onFailure {
                sendEffect(FeedEffect.ShowMessage("收藏失败，请重试"))
            }
        }
    }
}
