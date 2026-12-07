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
    val avatarUrl: String = "",
    val type: ConversationType = ConversationType.USER,
)

enum class ConversationType {
    SYSTEM,
    INTERACTION,
    FOLLOWER,
    USER,
}

data class QuickInteraction(
    val title: String,
    val subtitle: String,
    val unreadCount: Int,
    val type: ConversationType,
)

data class MessageUiState(
    val conversations: List<Conversation> = emptyList(),
    val quickInteractions: List<QuickInteraction> = listOf(
        QuickInteraction("赞和@", "有人赞了你的作品", 3, ConversationType.INTERACTION),
        QuickInteraction("新增粉丝", "创作者小明 关注了你", 1, ConversationType.FOLLOWER),
        QuickInteraction("评论互动", "收到 2 条精彩评论", 2, ConversationType.INTERACTION),
        QuickInteraction("系统通知", "欢迎体验全新版本短视频", 0, ConversationType.SYSTEM),
    ),
    val selectedTab: String = "全部",
    val tabs: List<String> = listOf("全部", "私信", "官方"),
    val isLoading: Boolean = false,
) : UiState<List<Conversation>>

sealed interface MessageEvent : UiEvent {
    data class OpenConversation(val id: String) : MessageEvent
    data class SelectTab(val tab: String) : MessageEvent
    data object MarkAllRead : MessageEvent
}

sealed interface MessageEffect : UiEffect {
    data class ShowMessage(val text: String) : MessageEffect
}

/** 消息通知 ViewModel：支持私信、互动提醒、未读数与批量已读。 */
@HiltViewModel
class MessageViewModel @Inject constructor() :
    BaseViewModel<MessageUiState, MessageEvent, MessageEffect>(MessageUiState()) {

    init {
        loadConversations()
    }

    private fun loadConversations() {
        setState {
            copy(
                conversations = listOf(
                    Conversation("1", "系统通知助手", "欢迎使用短视频平台！快去发布你的首个作品吧", "刚刚", 1, type = ConversationType.SYSTEM),
                    Conversation("2", "互动小助手", "「短视频达人」赞了你的短视频作品", "10:24", 3, type = ConversationType.INTERACTION),
                    Conversation("3", "张三", "在吗？一起拍个微短剧视频吧！", "昨天", 0, type = ConversationType.USER),
                    Conversation("4", "李四", "看了你的视频，剪辑效果太赞了！", "前天", 2, type = ConversationType.USER),
                    Conversation("5", "创作者支持中心", "您的作品已获得官方流量推荐加成", "3天前", 0, type = ConversationType.SYSTEM),
                ),
            )
        }
    }

    override fun onEvent(event: MessageEvent) {
        when (event) {
            is MessageEvent.OpenConversation ->
                sendEffect(MessageEffect.ShowMessage("打开会话：${event.id}"))

            is MessageEvent.SelectTab ->
                setState { copy(selectedTab = event.tab) }

            MessageEvent.MarkAllRead -> {
                setState {
                    copy(
                        conversations = conversations.map { it.copy(unread = 0) },
                        quickInteractions = quickInteractions.map { it.copy(unreadCount = 0) },
                    )
                }
                sendEffect(MessageEffect.ShowMessage("已全部标记为已读"))
            }
        }
    }
}
