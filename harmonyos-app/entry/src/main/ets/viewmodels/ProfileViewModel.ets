import { User, ProfileData, CreatorStats } from '../models/User';
import { Video } from '../models/Video';
import { Result, PageResult } from '../common/Result';
import userApi from '../api/UserApi';
import AuthUtil from '../utils/AuthUtil';

// 个人主页 / 创作者中心 ViewModel
@Observed
export class ProfileViewModel {
  @Track user: User | null = null;
  @Track works: Video[] = [];
  @Track liked: Video[] = [];
  @Track collected: Video[] = [];
  @Track following: boolean = false;
  @Track currentTab: number = 0;
  @Track isLoading: boolean = false;
  @Track errorMsg: string = '';
  @Track stats: CreatorStats | null = null;
  private userId: string = '';

  async loadProfile(userId: string): Promise<void> {
    this.userId = userId;
    this.isLoading = true;
    const result: Result<ProfileData> = await userApi.getProfile(userId);
    if (result.isSuccess() && result.data) {
      this.user = result.data.user;
      this.following = result.data.following;
    } else {
      this.errorMsg = result.message;
    }
    this.isLoading = false;
    await this.loadTab(0);
  }

  // tab: 0-作品 1-喜欢 2-收藏
  async loadTab(tab: number): Promise<void> {
    this.currentTab = tab;
    this.isLoading = true;
    let result: Result<PageResult<Video>>;
    if (tab === 1) {
      result = await userApi.getUserLikes(this.userId);
    } else if (tab === 2) {
      result = await userApi.getUserCollections(this.userId);
    } else {
      result = await userApi.getUserWorks(this.userId);
    }
    if (result.isSuccess() && result.data) {
      if (tab === 1) {
        this.liked = result.data.list.slice();
      } else if (tab === 2) {
        this.collected = result.data.list.slice();
      } else {
        this.works = result.data.list.slice();
      }
    } else {
      this.errorMsg = result.message;
    }
    this.isLoading = false;
  }

  async toggleFollow(): Promise<void> {
    const previous = this.following;
    this.following = !previous;
    const result = await userApi.followUser(this.userId, this.following);
    if (!result.isSuccess()) {
      this.following = previous;
      this.errorMsg = result.message;
    }
  }

  async loadCreatorStats(): Promise<void> {
    const result = await userApi.getCreatorStats();
    if (result.isSuccess() && result.data) {
      this.stats = result.data;
    }
  }

  // 当前登录用户
  currentUser(): User | null {
    return AuthUtil.getUser();
  }
}
