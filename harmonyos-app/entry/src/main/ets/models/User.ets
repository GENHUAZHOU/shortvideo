// 用户基础信息
export interface User {
  id: string;
  nickname: string;
  avatar: string;
  signature: string;
  verified: boolean;
  followerCount: number;
  followingCount: number;
  likeCount: number;
  worksCount: number;
}

export class UserItem implements User {
  id: string = '';
  nickname: string = '';
  avatar: string = '';
  signature: string = '';
  verified: boolean = false;
  followerCount: number = 0;
  followingCount: number = 0;
  likeCount: number = 0;
  worksCount: number = 0;
}

// 个人主页聚合数据
export interface ProfileData {
  user: User;
  following: boolean;
  worksCount: number;
  likeCount: number;
}

// 登录结果
export interface LoginResult {
  token: string;
  user: User;
}

// 消息通知
export interface Message {
  id: string;
  type: number;
  title: string;
  content: string;
  avatar: string;
  read: boolean;
  createdAt: number;
}

// 创作者中心统计
export interface CreatorStats {
  playCount: number;
  likeCount: number;
  followerCount: number;
  income: number;
  todayPublish: number;
}
