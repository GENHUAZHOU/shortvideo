import Taro from '@tarojs/taro'
import { http } from './request'
import { API_BASE_URL } from '../utils/constants'
import { getToken } from '../utils/auth'
import type { CategoryItem, FeedPage, PageResult, UserProfile, VideoDto, VideoItem } from '../types/api'

/** Tab 唯一标识：'following' 为关注流，'category_<id>' 为服务端分类。 */
export type FeedTab = string

export interface FeedTabOption {
  key: FeedTab
  name: string
  categoryId?: number
}

/** 兜底 Tab（接口不可用时展示） */
export const DEFAULT_FEED_TABS: FeedTabOption[] = [
  { key: 'following', name: '关注' },
  { key: 'recommend', name: '推荐' }
]

/** 首页动态 Tab：公开的一级分类列表，无需登录 */
export async function getFeedTabs(): Promise<FeedTabOption[]> {
  try {
    const categories = await http.get<CategoryItem[]>('/api/categories')
    return [
      DEFAULT_FEED_TABS[0],
      ...categories.map((item) => ({
        key: `category_${item.id}`,
        name: item.name,
        categoryId: item.id
      }))
    ]
  } catch (error) {
    console.error('[video] 加载分类 Tab 失败，使用默认配置', error)
    return DEFAULT_FEED_TABS
  }
}

/** 后端 Video 实体 -> 前端 VideoItem 视图模型 */
export function mapVideoDto(dto: VideoDto): VideoItem {
  const author: UserProfile = {
    id: String(dto.creatorId ?? dto.id),
    nickname: dto.creatorName || '未知用户',
    avatar: dto.creatorAvatar || '',
    signature: '',
    gender: 0,
    district: '',
    followers: 0,
    followings: 0,
    likes: 0,
    works: 0,
    followed: false
  }
  return {
    id: String(dto.id),
    title: dto.title,
    description: dto.description || '',
    cover: dto.coverUrl || '',
    playUrl: dto.playUrl || '',
    tags: [],
    author,
    likeCount: dto.likeCount || 0,
    commentCount: dto.commentCount || 0,
    collectCount: dto.favoriteCount || 0,
    shareCount: dto.shareCount || 0,
    duration: dto.duration || 0,
    location: '',
    createdAt: dto.createdAt || '',
    liked: false,
    collected: false
  }
}

/** 推荐 / 关注 / 分类视频流分页（page 从 1 开始） */
export async function getFeed(categoryId?: number, page = 1, size = 10): Promise<FeedPage<VideoItem>> {
  const result = await http.get<FeedPage<VideoDto>>('/api/videos/feed', { categoryId, page, size })
  return {
    list: result.list.map(mapVideoDto),
    page: result.page,
    hasMore: result.hasMore
  }
}

/** 视频详情 */
export async function getVideoDetail(id: string): Promise<VideoItem> {
  const dto = await http.get<VideoDto>(`/api/videos/${id}`)
  return mapVideoDto(dto)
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
