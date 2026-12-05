import service, { http } from './request'
import type { FeedPage, PageResult, Video } from '@/types'

export interface VideoQuery {
  current?: number
  size?: number
  status?: number
  keyword?: string
}

export const videoApi = {
  adminPage(params: VideoQuery) {
    return http.get<PageResult<Video>>('/admin/videos', params as Record<string, unknown>)
  },

  creatorPage(params: VideoQuery) {
    return http.get<PageResult<Video>>('/creator/videos', params as Record<string, unknown>)
  },

  detail(id: number) {
    return http.get<Video>(`/videos/${id}`)
  },

  recommend(categoryId?: number, page = 1, size = 20) {
    return http.get<FeedPage<Video>>('/videos/recommend', { categoryId, page, size })
  },

  publish(id: number) {
    return http.put<void>(`/creator/videos/${id}/publish`)
  },

  offline(id: number) {
    return http.put<void>(`/admin/videos/${id}/offline`)
  },

  remove(id: number) {
    return http.delete<void>(`/creator/videos/${id}`)
  },

  /** 上传视频（支持进度回调）。 */
  upload(formData: FormData, onProgress?: (percent: number) => void) {
    return service.post<{ code: number; data: number; message: string }>(
      '/creator/videos/upload',
      formData,
      {
        headers: { 'Content-Type': 'multipart/form-data' },
        onUploadProgress: (event) => {
          if (event.total && onProgress) {
            onProgress(Math.round((event.loaded * 100) / event.total))
          }
        }
      }
    ).then((res) => (res.data as { data: number }).data)
  }
}
