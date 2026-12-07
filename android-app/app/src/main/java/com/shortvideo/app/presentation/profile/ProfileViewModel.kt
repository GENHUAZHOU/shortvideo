package com.shortvideo.app.presentation.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.model.Video
import com.shortvideo.app.domain.repository.AuthRepository
import com.shortvideo.app.domain.repository.UserRepository
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ProfileTab { WORKS, LIKED, FAVORITES }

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
    data object Logout : ProfileEvent
}

sealed interface ProfileEffect : UiEffect {
    data object OpenCreatorCenter : ProfileEffect
    data object OpenLogin : ProfileEffect
    data object LoggedOut : ProfileEffect
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle,
) : BaseViewModel<ProfileUiState, ProfileEvent, ProfileEffect>(
    ProfileUiState(userId = savedStateHandle["userId"] ?: "me"),
) {

    init {
        observeUser()
    }

    override fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.SelectTab -> {
                setState { copy(tab = event.tab) }
                val targetId = uiState.value.user?.id ?: uiState.value.userId
                if (targetId != "me" && targetId.isNotBlank()) {
                    loadWorks(targetId)
                }
            }

            ProfileEvent.Refresh -> observeUser()
            ProfileEvent.OpenCreatorCenter -> sendEffect(ProfileEffect.OpenCreatorCenter)
            ProfileEvent.OpenLogin -> sendEffect(ProfileEffect.OpenLogin)
            ProfileEvent.Logout -> logout()
        }
    }

    private fun observeUser() {
        val navUserId = uiState.value.userId
        if (navUserId == "me" || navUserId.isBlank()) {
            viewModelScope.launch {
                authRepository.observeCurrentUser().collect { user ->
                    setState { copy(user = user, isLoading = false, error = null) }
                    if (user != null) {
                        loadWorks(user.id)
                    }
                }
            }
        } else {
            loadProfile(navUserId)
        }
    }

    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            sendEffect(ProfileEffect.LoggedOut)
        }
    }

    private fun loadWorks(targetUserId: String) {
        viewModelScope.launch {
            val type = when (uiState.value.tab) {
                ProfileTab.WORKS -> "works"
                ProfileTab.LIKED -> "liked"
                ProfileTab.FAVORITES -> "favorites"
            }
            val videos = runCatching { userRepository.getUserWorks(targetUserId, type, 1) }
                .getOrDefault(emptyList())
            setState { copy(videos = videos) }
        }
    }

    private fun loadProfile(targetUserId: String) {
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val user = runCatching { userRepository.getUser(targetUserId) }.getOrNull()
            setState {
                copy(
                    user = user,
                    isLoading = false,
                    error = if (user == null) "资料加载失败" else null,
                )
            }
            if (user != null) {
                loadWorks(targetUserId)
            }
        }
    }
}
