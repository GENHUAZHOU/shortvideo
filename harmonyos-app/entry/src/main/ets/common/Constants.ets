// 全局常量：后端地址、存储键、分页大小等
export class Constants {
  static readonly BASE_URL: string = 'https://api.example.com/v1';
  static readonly PREFS_NAME: string = 'short_video_prefs';
  static readonly DB_NAME: string = 'short_video.db';
  static readonly TOKEN_KEY: string = 'auth_token';
  static readonly USER_KEY: string = 'current_user';
  static readonly PAGE_SIZE: number = 10;
  static readonly SPLASH_DELAY_MS: number = 1500;
  static readonly REQUEST_TIMEOUT_MS: number = 15000;

  static readonly PATH_CATEGORIES: string = '/api/categories';
  static readonly PATH_RECOMMEND: string = '/feed/recommend';
  static readonly PATH_FOLLOWING: string = '/feed/following';
  static readonly PATH_VIDEO_DETAIL: string = '/video/detail';
  static readonly PATH_COMMENTS: string = '/video/comments';
  static readonly PATH_PUBLISH: string = '/video/publish';
  static readonly PATH_LOGIN_SMS: string = '/auth/sms';
  static readonly PATH_LOGIN: string = '/auth/login';
}

// 首页信息流标签
export enum FeedTabType {
  FOLLOW = 0,
  RECOMMEND = 1
}

// 发布流程状态
export enum PublishState {
  IDLE = 0,
  SELECTED = 1,
  UPLOADING = 2,
  SUCCESS = 3,
  FAILED = 4
}
