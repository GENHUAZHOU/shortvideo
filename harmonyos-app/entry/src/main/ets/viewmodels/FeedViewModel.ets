import { Video } from '../models/Video';
import { Comment } from '../models/Comment';
import { Category } from '../models/Category';
import { FeedTab, FEED_TABS } from '../models/FeedTab';
import { FeedTabType } from '../common/Constants';
import { Result, PageResult } from '../common/Result';
import videoApi from '../api/VideoApi';
import StorageUtil from '../utils/StorageUtil';

// 首页信息流 ViewModel：@Observed + @Track 驱动 UI 刷新
@Observed
export class FeedViewModel {
  @Track tabs: FeedTab[] = FEED_TABS;
  @Track videos: Video[] = [];
  @Track comments: Comment[] = [];
  @Track isLoading: boolean = false;
  @Track isRefreshing: boolean = false;
  @Track hasMore: boolean = true;
  @Track errorMsg: string = '';
  @Track currentTab: number = FeedTabType.RECOMMEND;
  private cursor: string = '';

  // 加载首页动态 Tab（关注固定 + 服务端一级分类），并默认选中第一个分类
  async loadTabs(): Promise<void> {
    const result: Result<Category[]> = await videoApi.getCategories();
    const categories: Category[] = result.isSuccess() && result.data ? result.data : [];
    const tabs: FeedTab[] = [FEED_TABS[0]];
    for (const item of categories) {
      tabs.push({
        id: item.id,
        name: item.name,
        key: `category_${item.id}`,
        icon: item.icon ?? '',
        categoryId: item.id
      });
    }
    this.tabs = tabs;
    let initialIndex: number = tabs.findIndex((item: FeedTab) => item.categoryId !== undefined);
    if (initialIndex < 0) {
      initialIndex = tabs.findIndex((item: FeedTab) => item.key === 'recommend');
    }
    await this.loadFeed(initialIndex >= 0 ? initialIndex : 0, true);
  }

  // 首次加载或下拉刷新
  async loadFeed(tab: number, refresh: boolean = false): Promise<void> {
    if (this.isLoading) {
      return;
    }
    this.currentTab = tab;
    this.isLoading = !refresh;
    this.isRefreshing = refresh;
    this.errorMsg = '';
    if (refresh) {
      this.cursor = '';
    }
    const tabItem: FeedTab | undefined = this.tabs[tab];
    const result: Result<PageResult<Video>> = tabItem?.categoryId !== undefined
      ? await videoApi.getRecommendFeed(this.cursor, tabItem.categoryId)
      : await videoApi.getFollowingFeed(this.cursor);
    if (result.isSuccess() && result.data) {
      const page: PageResult<Video> = result.data;
      this.videos = refresh ? page.list.slice() : this.videos.concat(page.list);
      this.cursor = page.cursor;
      this.hasMore = page.hasMore;
      this.cacheFirstPage(this.videos);
    } else {
      this.errorMsg = result.message;
    }
    this.isLoading = false;
    this.isRefreshing = false;
  }

  // 上拉加载更多
  async loadMore(tab: number): Promise<void> {
    if (!this.hasMore || this.isLoading) {
      return;
    }
    await this.loadFeed(tab, false);
  }

  // 点赞：先更新 UI，失败时回滚
  async toggleLike(index: number): Promise<void> {
    const target = this.videos[index];
    if (!target) {
      return;
    }
    const previousLiked = target.liked;
    const previousCount = target.likeCount;
    target.liked = !previousLiked;
    target.likeCount += previousLiked ? -1 : 1;
    this.videos = this.videos.slice();
    const result = await videoApi.likeVideo(target.id, target.liked);
    if (!result.isSuccess()) {
      target.liked = previousLiked;
      target.likeCount = previousCount;
      this.videos = this.videos.slice();
      this.errorMsg = result.message;
    }
  }

  // 收藏
  async toggleCollect(index: number): Promise<void> {
    const target = this.videos[index];
    if (!target) {
      return;
    }
    const previous = target.collected;
    target.collected = !previous;
    target.collectCount += previous ? -1 : 1;
    this.videos = this.videos.slice();
    const result = await videoApi.collectVideo(target.id, target.collected);
    if (!result.isSuccess()) {
      target.collected = previous;
      target.collectCount += previous ? 1 : -1;
      this.videos = this.videos.slice();
    }
  }

  // 评论列表
  async loadComments(videoId: string): Promise<void> {
    const result = await videoApi.getComments(videoId);
    if (result.isSuccess() && result.data) {
      this.comments = result.data.list.slice();
    } else {
      this.errorMsg = result.message;
    }
  }

  async sendComment(videoId: string, content: string): Promise<void> {
    const result = await videoApi.postComment(videoId, content);
    if (result.isSuccess() && result.data) {
      this.comments = [result.data].concat(this.comments);
    } else {
      this.errorMsg = result.message;
    }
  }

  private async cacheFirstPage(list: Video[]): Promise<void> {
    if (list.length === 0) {
      return;
    }
    const first = list[0];
    await StorageUtil.cacheVideo(first.id, first.title, first.coverUrl, first.playUrl);
  }
}
