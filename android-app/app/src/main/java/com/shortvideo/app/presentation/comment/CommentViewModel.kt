package com.shortvideo.app.presentation.comment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.Comment
import com.shortvideo.app.domain.repository.VideoRepository
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CommentUiState(
    val videoId: String = "",
    val comments: List<Comment> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
) : UiState<List<Comment>>

sealed interface CommentEvent : UiEvent {
    data class Init(val videoId: String) : CommentEvent
    data class InputChanged(val value: String) : CommentEvent
    data object Submit : CommentEvent
    data object Refresh : CommentEvent
}

sealed interface CommentEffect : UiEffect {
    data class ShowMessage(val text: String) : CommentEffect
}

@HiltViewModel
class CommentViewModel @Inject constructor(
    private val repository: VideoRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<CommentUiState, CommentEvent, CommentEffect>(
    CommentUiState(videoId = savedStateHandle["videoId"] ?: ""),
) {

    init {
        if (uiState.value.videoId.isNotBlank()) {
            loadComments(uiState.value.videoId)
        }
    }

    override fun onEvent(event: CommentEvent) {
        when (event) {
            is CommentEvent.Init -> {
                if (uiState.value.videoId != event.videoId) {
                    setState { copy(videoId = event.videoId) }
                    loadComments(event.videoId)
                } else if (uiState.value.comments.isEmpty()) {
                    loadComments(event.videoId)
                }
            }
            is CommentEvent.InputChanged -> setState { copy(input = event.value) }
            CommentEvent.Submit -> submit()
            CommentEvent.Refresh -> loadComments(uiState.value.videoId)
        }
    }

    private fun loadComments(videoId: String = uiState.value.videoId) {
        if (videoId.isBlank()) return
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { repository.getComments(videoId, 1) }
                .onSuccess { list -> setState { copy(comments = list, isLoading = false) } }
                .onFailure { error ->
                    setState { copy(isLoading = false, error = error.message ?: "评论加载失败") }
                }
        }
    }

    private fun submit() {
        val videoId = uiState.value.videoId
        val content = uiState.value.input.trim()
        if (content.isBlank()) {
            sendEffect(CommentEffect.ShowMessage("请输入评论内容"))
            return
        }
        viewModelScope.launch {
            repository.postComment(videoId, content)
                .onSuccess { comment ->
                    setState {
                        copy(comments = listOf(comment) + comments, input = "")
                    }
                }
                .onFailure {
                    sendEffect(CommentEffect.ShowMessage("评论发送失败"))
                }
        }
    }
}
