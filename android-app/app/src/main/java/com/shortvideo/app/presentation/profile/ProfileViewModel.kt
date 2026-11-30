package com.shortvideo.app.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.UserRepository
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ProfileTab { WORKS, LIKED, FOLLOWING }

data class ProfileUiState(
    val userId: String = "me",
    val user: User? = null,
    val tab: ProfileTab = ProfileTab.WORKS,
    val videos: List<Video> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
) : UiState<User>

sealed interface ProfileEvent : UiEvent {
    data class SelectTab(val tab: ProfileTab) : ProfileEvent
    data object Refresh : ProfileEvent
    data object OpenCreatorCenter : ProfileEvent
    data object OpenLogin : ProfileEvent
}

sealed interface ProfileEffect : UiEffect {
    data object OpenCreatorCenter : ProfileEffect
    data object OpenLogin : ProfileEffect
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<ProfileUiState, ProfileEvent, ProfileEffect>(
    ProfileUiState(userId = savedStateHandle["userId"] ?: "me"),
) {

    init {
        loadProfile()
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.SelectTab -> {
                setState { copy(tab = event.tab) }
                loadProfile()
            }

            ProfileEvent.Refresh -> loadProfile()
            ProfileEvent.OpenCreatorCenter -> sendEffect(ProfileEffect.OpenCreatorCenter)
            ProfileEvent.OpenLogin -> sendEffect(ProfileEffect.OpenLogin)
        }
    }

    private fun loadProfile() {
        val id = uiState.value.userId
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val type = when (uiState.value.tab) {
                ProfileTab.WORKS -> "works"
                ProfileTab.LIKED -> "liked"
                ProfileTab.FOLLOWING -> "following"
            }
            val user = runCatching { userRepository.getUser(id) }.getOrNull()
            val videos = runCatching { userRepository.getUserWorks(id, type, 1) }
                .getOrDefault(emptyList())
            setState {
                copy(
                    user = user,
                    videos = videos,
                    isLoading = false,
                    error = if (user == null) "资料加载失败" else null,
                )
            }
        }
    }
}
