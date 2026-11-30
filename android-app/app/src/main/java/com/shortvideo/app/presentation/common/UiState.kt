package com.shortvideo.app.presentation.common

/** 单向数据流三要素：状态、事件、副作用。 */

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/** 用户交互事件，由 ViewModel 的 onEvent 统一处理。 */
interface UiEvent

/** 一次性副作用，如 Toast、跳转、关闭页面。 */
interface UiEffect
