package com.shortvideo.app.domain.usecase

import com.shortvideo.app.domain.model.User
import com.shortvideo.app.domain.repository.AuthRepository
import javax.inject.Inject

/** 账号密码登录。 */
class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(account: String, password: String): Result<User> =
        repository.login(account, password)
}
