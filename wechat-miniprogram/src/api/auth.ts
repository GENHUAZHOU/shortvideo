import { http } from './request'
import type { LoginData, LoginResult } from '../types/api'

/** 用户名 + 密码登录，返回 accessToken 与用户信息 */
export function loginByUsername(username: string, password: string) {
  return http.post<LoginData>(
    '/api/auth/user/login',
    { username, password },
    { skipAuth: true }
  )
}

/** 刷新 token */
export function refreshToken(token: string) {
  return http.post<LoginResult>('/api/auth/refresh', { refreshToken: token }, { skipAuth: true })
}

/** 通知后端注销（本地 token 由 utils/auth 清理） */
export function logoutApi() {
  return http.post<null>('/api/auth/logout').catch(() => null)
}
