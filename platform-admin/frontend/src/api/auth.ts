import { http, tokenStorage } from './request'
import type { LoginParams, LoginResult, RegisterParams, UserInfo } from '@/types'

function persistSession(res: LoginResult) {
  tokenStorage.set(res.accessToken, res.refreshToken)
  localStorage.setItem('user_info', JSON.stringify(res.userInfo))
  return res
}

export const authApi = {
  adminLogin(params: LoginParams) {
    return http.post<LoginResult>('/auth/admin/login', params).then(persistSession)
  },

  userLogin(params: LoginParams) {
    return http.post<LoginResult>('/auth/user/login', params).then(persistSession)
  },

  register(params: RegisterParams) {
    return http.post<LoginResult>('/auth/register', params).then(persistSession)
  },

  refresh(refreshToken: string) {
    return http.post<LoginResult>('/auth/refresh', { refreshToken }).then((res) => {
      tokenStorage.set(res.accessToken, res.refreshToken)
      return res
    })
  },

  logout() {
    return http.post<void>('/auth/logout').finally(() => tokenStorage.clear())
  },

  me() {
    return http.get<UserInfo>('/auth/me')
  },

  currentUser(): UserInfo | null {
    const raw = localStorage.getItem('user_info')
    if (!raw) return null
    try {
      return JSON.parse(raw) as UserInfo
    } catch {
      return null
    }
  }
}
