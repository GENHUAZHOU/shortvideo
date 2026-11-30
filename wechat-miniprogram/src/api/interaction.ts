import Taro from '@tarojs/taro'
import { http } from './request'
import type { InteractionResult } from '../types/api'

/** 点赞 / 取消点赞 */
export function likeVideo(videoId: string, like: boolean) {
  return http.post<InteractionResult>(`/api/videos/${videoId}/like`, { like })
}

/** 收藏 / 取消收藏 */
export function collectVideo(videoId: string, collect: boolean) {
  return http.post<InteractionResult>(`/api/videos/${videoId}/collect`, { collect })
}

/** 上报分享（后端计数） */
export function reportShare(videoId: string) {
  return http.post<InteractionResult>(`/api/videos/${videoId}/share`).catch(() => null)
}

/**
 * 请求订阅消息授权，模板 ID 在 constants.ts 集中配置。
 * 用户点击「允许」后返回 true。
 */
export function requestSubscribe(templateIds: string[]): Promise<boolean> {
  return new Promise((resolve) => {
    if (process.env.TARO_ENV !== 'weapp') {
      resolve(false)
      return
    }
    Taro.requestSubscribeMessage({
      tmplIds: templateIds,
      success: (res) => {
        const accepted = templateIds.some((id) => res[id] === 'accept')
        resolve(accepted)
      },
      fail: () => resolve(false)
    })
  })
}
