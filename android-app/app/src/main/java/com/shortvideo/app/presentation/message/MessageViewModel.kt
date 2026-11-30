package com.shortvideo.app.presentation.message

import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class Conversation(
    val id: String,
    val title: String,
    val preview: String,
    val time: String,
    val unread: Int = 0,
)

data class MessageUiState(
    val conversations: List<Conversation> = emptyList(),
    val isLoading: Boolean = false,
) : UiState<List<Conversation>>

sealed interface MessageEvent : UiEvent {
    data class OpenConversation(val id: String) : MessageEvent
}

sealed interface MessageEffect : UiEffect {
    data class ShowMessage(val text: String) : MessageEffect
}

/** 消息通知骨架：当前展示示例会话，后续对接 IM / 通知服务。 */
@HiltViewModel
class MessageViewModel @Inject constructor() :
    BaseViewModel<MessageUiState, MessageEvent, MessageEffect>(MessageUiState()) {

    init {
        setState {
            copy(
                conversations = listOf(
                    Conversation("1", "系统通知", "欢迎使用短视频平台", "刚刚", 1),
                    Conversation("2", "互动消息", "有人赞了你的作品", "10:24", 3),
                    Conversation("3", "张三", "在吗？一起拍个视频", "昨天"),
                ),
            )
        }
    }

    override fun onEvent(event: MessageEvent) {
        when (event) {
            is MessageEvent.OpenConversation ->
                sendEffect(MessageEffect.ShowMessage("打开会话：${event.id}"))
        }
    }
}
