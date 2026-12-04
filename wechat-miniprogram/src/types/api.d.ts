// 后端通用响应与数据模型，字段按实际接口协议调整

export interface ApiResponse<T> {
  code: number
  data: T
  message: string
}

export interface PageResult<T> {
  list: T[]
  cursor: string
  hasMore: boolean
}

/** 一级分类（首页动态 Tab 数据源） */
export interface CategoryItem {
  id: number
  name: string
  icon?: string
  sort?: number
  parentId?: number
  status?: number
}

export interface UserProfile {
  id: string
  nickname: string
  avatar: string
  signature: string
  gender: number
  district: string
  followers: number
  followings: number
  likes: number
  works: number
  followed: boolean
}

export interface VideoItem {
  id: string
  title: string
  description: string
  cover: string
  playUrl: string
  tags: string[]
  author: UserProfile
  likeCount: number
  commentCount: number
  collectCount: number
  shareCount: number
  duration: number
  location: string
  createdAt: string
  liked: boolean
  collected: boolean
}

export interface CommentItem {
  id: string
  videoId: string
  user: Pick<UserProfile, 'id' | 'nickname' | 'avatar'>
  content: string
  likeCount: number
  liked: boolean
  createdAt: string
  replyTo?: string
}

export interface LoginResult {
  token: string
  refreshToken?: string
  user: UserProfile
}

export interface InteractionResult {
  liked: boolean
  collected: boolean
  likeCount: number
  collectCount: number
  shareCount: number
}

export interface CreatorStats {
  playCount: number
  likeCount: number
  followerCount: number
  workCount: number
  todayPlayCount: number
  todayLikeCount: number
}
