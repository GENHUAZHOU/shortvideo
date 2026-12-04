import http from './HttpClient';
import { Constants } from '../common/Constants';
import { Result, PageResult } from '../common/Result';
import { Video, PublishParams } from '../models/Video';
import { Comment } from '../models/Comment';
import { Category } from '../models/Category';

// 视频相关接口
class VideoApi {
  // 首页动态 Tab：公开的一级分类列表，无需登录
  getCategories(): Promise<Result<Category[]>> {
    return http.get<Category[]>(Constants.PATH_CATEGORIES);
  }

  // 推荐流 / 分类流
  getRecommendFeed(cursor: string = '', categoryId?: number): Promise<Result<PageResult<Video>>> {
    const params: Record<string, Object> = {
      'cursor': cursor,
      'size': Constants.PAGE_SIZE
    };
    if (categoryId !== undefined) {
      params['categoryId'] = categoryId;
    }
    return http.get<PageResult<Video>>(Constants.PATH_RECOMMEND, params);
  }

  // 关注流
  getFollowingFeed(cursor: string = ''): Promise<Result<PageResult<Video>>> {
    return http.get<PageResult<Video>>(Constants.PATH_FOLLOWING, {
      'cursor': cursor,
      'size': Constants.PAGE_SIZE
    });
  }

  // 视频详情
  getVideoDetail(videoId: string): Promise<Result<Video>> {
    return http.get<Video>(Constants.PATH_VIDEO_DETAIL, { 'id': videoId });
  }

  // 评论列表
  getComments(videoId: string, cursor: string = ''): Promise<Result<PageResult<Comment>>> {
    return http.get<PageResult<Comment>>(Constants.PATH_COMMENTS, {
      'videoId': videoId,
      'cursor': cursor,
      'size': Constants.PAGE_SIZE
    });
  }

  // 点赞 / 取消点赞
  likeVideo(videoId: string, liked: boolean): Promise<Result<boolean>> {
    return http.post<boolean>('/video/like', { 'videoId': videoId, 'liked': liked });
  }

  // 收藏 / 取消收藏
  collectVideo(videoId: string, collected: boolean): Promise<Result<boolean>> {
    return http.post<boolean>('/video/collect', { 'videoId': videoId, 'collected': collected });
  }

  // 发表评论
  postComment(videoId: string, content: string, replyTo: string = ''): Promise<Result<Comment>> {
    return http.post<Comment>('/video/comment', {
      'videoId': videoId,
      'content': content,
      'replyTo': replyTo
    });
  }

  // 分享计数
  shareVideo(videoId: string): Promise<Result<string>> {
    return http.post<string>('/video/share', { 'videoId': videoId });
  }

  // 发布视频（先上传文件，再提交元数据）
  publishVideo(params: PublishParams): Promise<Result<Video>> {
    return http.post<Video>(Constants.PATH_PUBLISH, params as Object);
  }

  // 搜索视频
  searchVideos(keyword: string, cursor: string = ''): Promise<Result<PageResult<Video>>> {
    return http.get<PageResult<Video>>('/search/video', {
      'keyword': keyword,
      'cursor': cursor,
      'size': Constants.PAGE_SIZE
    });
  }
}

export default new VideoApi();
