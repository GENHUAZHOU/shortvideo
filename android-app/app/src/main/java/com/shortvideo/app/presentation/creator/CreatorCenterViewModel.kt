package com.shortvideo.app.presentation.creator

import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.FeedTab
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.VideoRepository
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreatorCourse(
    val id: String,
    val title: String,
    val category: String,
    val readCount: String,
)

data class CreatorCenterUiState(
    val worksCount: String = "18",
    val totalLikes: String = "4.2万",
    val totalViews: String = "32.8万",
    val totalFollowers: String = "1.5万",
    val selectedTimeRange: String = "7天",
    val timeRanges: List<String> = listOf("7天", "30天", "累计"),
    val recentWorks: List<Video> = emptyList(),
    val courses: List<CreatorCourse> = listOf(
        CreatorCourse("1", "如何提升短视频前3秒完播率？", "爆款技巧", "2.4万次阅读"),
        CreatorCourse("2", "本周热门话题与音乐爆款拆解", "趋势分析", "1.8万次阅读"),
        CreatorCourse("3", "零基础短视频剪辑与画面调色指南", "基础入门", "3.1万次阅读"),
    ),
    val isLoading: Boolean = false,
    val error: String? = null,
) : UiState<Unit>

sealed interface CreatorCenterEvent : UiEvent {
    data class SelectTimeRange(val range: String) : CreatorCenterEvent
    data object Refresh : CreatorCenterEvent
}

sealed interface CreatorCenterEffect : UiEffect {
    data class ShowMessage(val text: String) : CreatorCenterEffect
}

@HiltViewModel
class CreatorCenterViewModel @Inject constructor(
    private val repository: VideoRepository,
) : BaseViewModel<CreatorCenterUiState, CreatorCenterEvent, CreatorCenterEffect>(CreatorCenterUiState()) {

    init {
        loadCreatorData()
    }

    override fun onEvent(event: CreatorCenterEvent) {
        when (event) {
            is CreatorCenterEvent.SelectTimeRange -> {
                setState { copy(selectedTimeRange = event.range) }
                loadCreatorData()
            }
            CreatorCenterEvent.Refresh -> loadCreatorData()
        }
    }

    private fun loadCreatorData() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            runCatching { repository.getFeed(FeedTab.RECOMMEND, 1, 6) }
                .onSuccess { page ->
                    setState {
                        copy(
                            recentWorks = page.videos,
                            isLoading = false,
                        )
                    }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, error = error.message) }
                }
        }
    }
}
