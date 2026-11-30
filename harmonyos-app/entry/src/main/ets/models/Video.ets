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

// 发布参数
export interface PublishParams {
  videoUri: string;
  coverUri: string;
  desc: string;
  topicList: string[];
  latitude: number;
  longitude: number;
}
