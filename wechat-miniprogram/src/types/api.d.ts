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

/** 信息流分页响应（对应后端 FeedPage） */
export interface FeedPage<T> {
  list: T[]
  page: number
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

/** 后端视频实体（对应 Result<FeedPage<Video>> 中的 Video） */
export interface VideoDto {
  id: number
  creatorId?: number
  title: string
  description?: string
  categoryId?: number
  coverUrl?: string
  objectName?: string
  playUrl?: string
  duration?: number
  width?: number
  height?: number
  status?: number
  viewCount?: number
  likeCount?: number
  favoriteCount?: number
  commentCount?: number
  shareCount?: number
  createdAt?: string
  updatedAt?: string
  creatorName?: string
  creatorAvatar?: string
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

/** 后端用户名密码登录返回的 data（/api/auth/user/login） */
export interface LoginData {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  userInfo: LoginUserInfo
}

/** 登录返回中的用户信息 */
export interface LoginUserInfo {
  userId: number
  username: string
  status: number
  roles: string[]
  permissions: string[]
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
