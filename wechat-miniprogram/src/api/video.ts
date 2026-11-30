import Taro from '@tarojs/taro'
import { http } from './request'
import { API_BASE_URL } from '../utils/constants'
import { getToken } from '../utils/auth'
import type { PageResult, VideoItem } from '../types/api'

export type FeedTab = 'recommend' | 'following'

/** 推荐 / 关注视频流分页 */
export function getFeed(tab: FeedTab, cursor = '', limit = 10) {
  return http.get<PageResult<VideoItem>>('/api/videos/feed', { tab, cursor, limit })
}

/** 视频详情 */
export function getVideoDetail(id: string) {
  return http.get<VideoItem>(`/api/videos/${id}`)
}

/** 搜索视频 */
export function searchVideos(keyword: string, cursor = '', limit = 20) {
  return http.get<PageResult<VideoItem>>('/api/videos/search', { keyword, cursor, limit })
}

/** 热搜词 */
export function getHotKeywords() {
  return http.get<string[]>('/api/videos/hot-keywords')
}

/** 附近 / 同城视频 */
export function getNearbyVideos(latitude: number, longitude: number, cursor = '') {
  return http.get<PageResult<VideoItem>>('/api/videos/nearby', { latitude, longitude, cursor })
}

export interface PublishVideoPayload {
  videoUrl: string
  cover: string
  description: string
  tags: string[]
  location?: string
}

/** 发布视频（先上传拿 URL，再提交元数据） */
export function publishVideo(payload: PublishVideoPayload) {
  return http.post<VideoItem>('/api/videos', payload as unknown as Record<string, unknown>)
}

/**
 * 使用 Taro.uploadFile 上传本地视频，返回可播放地址。
 * onProgress 回调用于展示上传进度。
 */
export function uploadVideo(filePath: string, onProgress?: (progress: number) => void): Promise<string> {
  return new Promise((resolve, reject) => {
    const task = Taro.uploadFile({
      url: `${API_BASE_URL}/api/upload/video`,
      filePath,
      name: 'file',
      formData: { type: 'video' },
      header: {
        Authorization: `Bearer ${getToken() || ''}`
      },
      success: (res) => {
        try {
          const body = JSON.parse(res.data) as { code: number; data: { url: string }; message?: string }
          if (body.code === 0 && body.data?.url) resolve(body.data.url)
          else reject(new Error(body.message || '上传失败'))
        } catch (error) {
          reject(error)
        }
      },
      fail: reject
    })
    if (onProgress) {
      task.onProgressUpdate((res) => onProgress(res.progress))
    }
  })
}
