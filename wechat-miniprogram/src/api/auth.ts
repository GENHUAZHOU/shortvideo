import Taro from '@tarojs/taro'
import { http } from './request'
import type { LoginResult } from '../types/api'

/** 用 wx.login 返回的 code 换取 token */
export function loginByCode(code: string) {
  return http.post<LoginResult>(
    '/api/auth/login',
    { code, platform: process.env.TARO_ENV },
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

/** 封装 wx.login，返回 code */
export function wxLogin(): Promise<string> {
  return new Promise((resolve, reject) => {
    Taro.login({
      success: (res) => {
        if (res.code) resolve(res.code)
        else reject(new Error('wx.login 未返回 code'))
      },
      fail: reject
    })
  })
}
