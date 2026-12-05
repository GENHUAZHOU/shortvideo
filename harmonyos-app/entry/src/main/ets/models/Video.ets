import { User } from './User';

// 视频实体：对应后端 /video 资源
export interface Video {
  id: string;
  title: string;
  desc: string;
  coverUrl: string;
  playUrl: string;
  duration: number;
  width: number;
  height: number;
  author: User;
  likeCount: number;
  commentCount: number;
  shareCount: number;
  collectCount: number;
  liked: boolean;
  collected: boolean;
  tags: string[];
  createdAt: number;
}

// 视频默认值实现，便于页面初始化与本地mock
export class VideoItem implements Video {
  id: string = '';
  title: string = '';
  desc: string = '';
  coverUrl: string = '';
  playUrl: string = '';
  duration: number = 0;
  width: number = 1080;
  height: number = 1920;
  author: User;
  likeCount: number = 0;
  commentCount: number = 0;
  shareCount: number = 0;
  collectCount: number = 0;
  liked: boolean = false;
  collected: boolean = false;
  tags: string[] = [];
  createdAt: number = 0;

  constructor(author: User) {
    this.author = author;
  }
}

// 后端视频实体（对应 Result<FeedPage<Video>> 中的 Video）
export interface VideoDto {
  id: number;
  creatorId?: number;
  title: string;
  description?: string;
  categoryId?: number;
  coverUrl?: string;
  objectName?: string;
  playUrl?: string;
  duration?: number;
  width?: number;
  height?: number;
  status?: number;
  viewCount?: number;
  likeCount?: number;
  favoriteCount?: number;
  commentCount?: number;
  shareCount?: number;
  createdAt?: string;
  updatedAt?: string;
  creatorName?: string;
  creatorAvatar?: string;
}

// 后端 Video 实体 -> 前端 Video 视图模型
export function mapVideoDto(dto: VideoDto): Video {
  return {
    id: String(dto.id),
    title: dto.title,
    desc: dto.description ?? '',
    coverUrl: dto.coverUrl ?? '',
    playUrl: dto.playUrl ?? '',
    duration: dto.duration ?? 0,
    width: dto.width ?? 1080,
    height: dto.height ?? 1920,
    author: {
      id: String(dto.creatorId ?? dto.id),
      nickname: dto.creatorName ?? '未知用户',
      avatar: dto.creatorAvatar ?? '',
      signature: '',
      verified: false,
      followerCount: 0,
      followingCount: 0,
      likeCount: 0,
      worksCount: 0
    },
    likeCount: dto.likeCount ?? 0,
    commentCount: dto.commentCount ?? 0,
    shareCount: dto.shareCount ?? 0,
    collectCount: dto.favoriteCount ?? 0,
    liked: false,
    collected: false,
    tags: [],
    createdAt: dto.createdAt ? Date.parse(dto.createdAt) : 0
  };
}

// 发布参数
export interface PublishParams {
  videoUri: string;
  coverUri: string;
  desc: string;
  topicList: string[];
  latitude: number;
  longitude: number;
}
