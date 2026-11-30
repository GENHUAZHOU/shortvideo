import http from './HttpClient';
import { Result, PageResult } from '../common/Result';
import { User, ProfileData, Message, CreatorStats } from '../models/User';
import { Video } from '../models/Video';

// 用户与社交关系接口
class UserApi {
  getUserInfo(userId: string): Promise<Result<User>> {
    return http.get<User>('/user/info', { 'userId': userId });
  }

  getProfile(userId: string): Promise<Result<ProfileData>> {
    return http.get<ProfileData>('/user/profile', { 'userId': userId });
  }

  getUserWorks(userId: string, cursor: string = ''): Promise<Result<PageResult<Video>>> {
    return http.get<PageResult<Video>>('/user/works', { 'userId': userId, 'cursor': cursor });
  }

  getUserLikes(userId: string, cursor: string = ''): Promise<Result<PageResult<Video>>> {
    return http.get<PageResult<Video>>('/user/likes', { 'userId': userId, 'cursor': cursor });
  }

  getUserCollections(userId: string, cursor: string = ''): Promise<Result<PageResult<Video>>> {
    return http.get<PageResult<Video>>('/user/collections', { 'userId': userId, 'cursor': cursor });
  }

  followUser(userId: string, follow: boolean): Promise<Result<boolean>> {
    return http.post<boolean>('/user/follow', { 'userId': userId, 'follow': follow });
  }

  updateProfile(nickname: string, avatar: string, signature: string): Promise<Result<User>> {
    return http.post<User>('/user/update', {
      'nickname': nickname,
      'avatar': avatar,
      'signature': signature
    });
  }

  getMessages(cursor: string = ''): Promise<Result<PageResult<Message>>> {
    return http.get<PageResult<Message>>('/message/list', { 'cursor': cursor });
  }

  markMessageRead(messageId: string): Promise<Result<boolean>> {
    return http.post<boolean>('/message/read', { 'messageId': messageId });
  }

  getCreatorStats(): Promise<Result<CreatorStats>> {
    return http.get<CreatorStats>('/creator/stats');
  }

  searchUsers(keyword: string): Promise<Result<PageResult<User>>> {
    return http.get<PageResult<User>>('/search/user', { 'keyword': keyword });
  }
}

export default new UserApi();
