// 信息流/发现页标签模型
export interface FeedTab {
  id: number;
  name: string;
  key: string;
  icon: string;
  categoryId?: number;
}

// 首页双流：关注 / 推荐
export const FEED_TABS: FeedTab[] = [
  { id: 0, name: '关注', key: 'following', icon: '' },
  { id: 1, name: '推荐', key: 'recommend', icon: '' }
];

// 发现页分类标签
export const DISCOVER_TABS: FeedTab[] = [
  { id: 0, name: '热点', key: 'hot', icon: '' },
  { id: 1, name: '音乐', key: 'music', icon: '' },
  { id: 2, name: '美食', key: 'food', icon: '' },
  { id: 3, name: '旅行', key: 'travel', icon: '' },
  { id: 4, name: '游戏', key: 'game', icon: '' }
];

// 个人主页作品/喜欢/收藏标签
export const PROFILE_TABS: FeedTab[] = [
  { id: 0, name: '作品', key: 'works', icon: '' },
  { id: 1, name: '喜欢', key: 'liked', icon: '' },
  { id: 2, name: '收藏', key: 'collected', icon: '' }
];
