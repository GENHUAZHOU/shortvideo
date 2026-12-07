package com.shortvideo.app.presentation.discover

import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscoverUiState(
    val query: String = "",
    val results: List<Video> = emptyList(),
    val isSearching: Boolean = false,
    val error: String? = null,
    val hotSearches: List<String> = listOf("搞笑短剧", "全网热播美食", "旅行风光大片", "流行音乐榜", "极限运动", "萌宠日常"),
    val selectedTopic: String? = null,
) : UiState<List<Video>>

sealed interface DiscoverEvent : UiEvent {
    data class QueryChanged(val query: String) : DiscoverEvent
    data class SearchKeyword(val keyword: String) : DiscoverEvent
    data object Search : DiscoverEvent
    data object Clear : DiscoverEvent
}

sealed interface DiscoverEffect : UiEffect {
    data class ShowMessage(val text: String) : DiscoverEffect
}

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    private val repository: VideoRepository,
) : BaseViewModel<DiscoverUiState, DiscoverEvent, DiscoverEffect>(DiscoverUiState()) {

    override fun onEvent(event: DiscoverEvent) {
        when (event) {
            is DiscoverEvent.QueryChanged -> setState { copy(query = event.query) }
            is DiscoverEvent.SearchKeyword -> searchWithKeyword(event.keyword)
            DiscoverEvent.Search -> search()
            DiscoverEvent.Clear -> setState { copy(query = "", results = emptyList(), error = null, selectedTopic = null) }
        }
    }

    private fun searchWithKeyword(keyword: String) {
        setState { copy(query = keyword, selectedTopic = keyword) }
        search()
    }

    private fun search() {
        val keyword = uiState.value.query.trim()
        if (keyword.isBlank()) {
            sendEffect(DiscoverEffect.ShowMessage("请输入搜索关键词"))
            return
        }
        setState { copy(isSearching = true, error = null) }
        viewModelScope.launch {
            runCatching { repository.searchVideos(keyword, 1) }
                .onSuccess { list ->
                    setState { copy(results = list, isSearching = false) }
                    if (list.isEmpty()) sendEffect(DiscoverEffect.ShowMessage("没有找到相关视频"))
                }
                .onFailure { error ->
                    setState { copy(isSearching = false, error = error.message ?: "搜索失败") }
                }
        }
    }
}
