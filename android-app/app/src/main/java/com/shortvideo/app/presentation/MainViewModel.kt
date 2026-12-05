package com.shortvideo.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shortvideo.app.data.datastore.UserPreferences
import com.shortvideo.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** 根页面 ViewModel：提供登录态流供 BottomBar 与路由拦截使用，并在启动时校验 refreshToken。 */
@HiltViewModel
class MainViewModel @Inject constructor(
    userPreferences: UserPreferences,
    authRepository: AuthRepository,
) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean> = userPreferences.isLoggedIn
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    init {
        // 下次启动 App：检查 refreshToken 并刷新会话。
        // 成功 -> 覆盖缓存为已登录；失败(令牌无效/过期) -> 清空缓存为未登录。
        // 无论结果如何均停留在首页（推荐页）。
        viewModelScope.launch {
            authRepository.checkAndRefreshToken()
        }
    }
}
