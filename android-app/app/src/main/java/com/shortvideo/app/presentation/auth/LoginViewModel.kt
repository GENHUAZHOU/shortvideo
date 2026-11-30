package com.shortvideo.app.presentation.auth

import androidx.lifecycle.viewModelScope
import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.repository.AuthRepository
import com.shortvideo.app.domain.usecase.LoginUseCase
import com.shortvideo.app.presentation.common.BaseViewModel
import com.shortvideo.app.presentation.common.UiEffect
import com.shortvideo.app.presentation.common.UiEvent
import com.shortvideo.app.presentation.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val account: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
) : UiState<User>

sealed interface LoginEvent : UiEvent {
    data class AccountChanged(val account: String) : LoginEvent
    data class PasswordChanged(val password: String) : LoginEvent
    data object Submit : LoginEvent
    data object Register : LoginEvent
}

sealed interface LoginEffect : UiEffect {
    data object LoginSuccess : LoginEffect
    data class ShowMessage(val text: String) : LoginEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val authRepository: AuthRepository,
) : BaseViewModel<LoginUiState, LoginEvent, LoginEffect>(LoginUiState()) {

    override fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.AccountChanged -> setState { copy(account = event.account, error = null) }
            is LoginEvent.PasswordChanged -> setState { copy(password = event.password, error = null) }
            LoginEvent.Submit -> login()
            LoginEvent.Register -> register()
        }
    }

    private fun login() {
        val (account, password) = uiState.value.account to uiState.value.password
        if (account.isBlank() || password.isBlank()) {
            sendEffect(LoginEffect.ShowMessage("请输入账号和密码"))
            return
        }
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            loginUseCase(account, password)
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(LoginEffect.LoginSuccess)
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, error = error.message ?: "登录失败") }
                }
        }
    }

    private fun register() {
        val current = uiState.value
        if (current.account.isBlank() || current.password.isBlank()) {
            sendEffect(LoginEffect.ShowMessage("请输入账号和密码"))
            return
        }
        setState { copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.register(current.account, current.password, "新用户")
                .onSuccess {
                    setState { copy(isLoading = false) }
                    sendEffect(LoginEffect.LoginSuccess)
                }
                .onFailure { error ->
                    setState { copy(isLoading = false, error = error.message ?: "注册失败") }
                }
        }
    }
}
