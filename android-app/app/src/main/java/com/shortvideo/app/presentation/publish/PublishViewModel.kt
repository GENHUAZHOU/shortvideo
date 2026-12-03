package com.shortvideo.app.presentation.publish

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.PublishDraft
import com.shortvideo.app.domain.usecase.PublishVideoUseCase
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import com.shortvideo.app.util.VideoFileHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PublishUiState(
    val localPath: String? = null,
    val title: String = "",
    val tags: List<String> = emptyList(),
    val tagInput: String = "",
    val progress: Float = 0f,
    val isPreparing: Boolean = false,
    val isPublishing: Boolean = false,
    val error: String? = null,
) : UiState<PublishDraft>

sealed interface PublishEvent : UiEvent {
    data class VideoSelected(val uri: String) : PublishEvent
    data class TitleChanged(val title: String) : PublishEvent
    data class TagInputChanged(val value: String) : PublishEvent
    data object AddTag : PublishEvent
    data class RemoveTag(val tag: String) : PublishEvent
    data class ShowMessage(val text: String) : PublishEvent
    data object Submit : PublishEvent
}

sealed interface PublishEffect : UiEffect {
    data object Published : PublishEffect
    data class ShowMessage(val text: String) : PublishEffect
}

@HiltViewModel
class PublishViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val publishVideoUseCase: PublishVideoUseCase,
) : BaseViewModel<PublishUiState, PublishEvent, PublishEffect>(PublishUiState()) {

    override fun onEvent(event: PublishEvent) {
        when (event) {
            is PublishEvent.VideoSelected -> prepareVideo(event.uri)
            is PublishEvent.TitleChanged -> setState { copy(title = event.title) }
            is PublishEvent.TagInputChanged -> setState { copy(tagInput = event.value) }
            PublishEvent.AddTag -> addTag()
            is PublishEvent.RemoveTag -> setState { copy(tags = tags - event.tag) }
            is PublishEvent.ShowMessage -> sendEffect(PublishEffect.ShowMessage(event.text))
            PublishEvent.Submit -> submit()
        }
    }

    private fun prepareVideo(uriString: String) {
        val previousPath = uiState.value.localPath
        viewModelScope.launch {
            setState { copy(isPreparing = true, progress = 0f, error = null) }
            runCatching { VideoFileHelper.copyToInternal(context, uriString) }
                .onSuccess { file ->
                    if (previousPath != file.absolutePath) {
                        VideoFileHelper.deleteQuietly(previousPath)
                    }
                    setState {
                        copy(
                            localPath = file.absolutePath,
                            isPreparing = false,
                            progress = 0f,
                            error = null,
                        )
                    }
                }
                .onFailure { error ->
                    val message = error.message ?: "视频准备失败"
                    setState { copy(isPreparing = false, error = message) }
                    sendEffect(PublishEffect.ShowMessage(message))
                }
        }
    }

    private fun addTag() {
        val tag = uiState.value.tagInput.trim().trimStart('#')
        if (tag.isBlank()) {
            sendEffect(PublishEffect.ShowMessage("请输入话题名称"))
            return
        }
        setState { copy(tags = if (tag in tags) tags else tags + tag, tagInput = "") }
    }

    private fun submit() {
        val current = uiState.value
        if (current.isPreparing) return
        val path = current.localPath
        if (path.isNullOrBlank()) {
            sendEffect(PublishEffect.ShowMessage("请先选择视频"))
            return
        }
        setState { copy(isPublishing = true, progress = 0f, error = null) }
        val draft = PublishDraft(localPath = path, title = current.title, tags = current.tags)
        viewModelScope.launch {
            publishVideoUseCase(draft, onProgress = { progress ->
                setState { copy(progress = progress) }
            })
                .onSuccess {
                    setState { copy(isPublishing = false, progress = 1f) }
                    sendEffect(PublishEffect.Published)
                }
                .onFailure { error ->
                    setState { copy(isPublishing = false, error = error.message ?: "发布失败") }
                    sendEffect(PublishEffect.ShowMessage(error.message ?: "发布失败"))
                }
        }
    }
}
