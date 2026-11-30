import router from '@ohos.router';
import { Video } from '../models/Video';
import { DISCOVER_TABS } from '../models/FeedTab';
import videoApi from '../api/VideoApi';
import { AppBar } from '../components/AppBar';
import { VideoCard } from '../components/VideoCard';
import { LoadingState, LoadState } from '../components/LoadingState';

// 搜索发现页：热门分类 + 关键词搜索结果
@Entry
@Component
struct DiscoverPage {
  @State keyword: string = '';
  @State activeTab: number = 0;
  @State videos: Video[] = [];
  @State loading: boolean = false;
  @State errorMsg: string = '';

  aboutToAppear(): void {
    this.loadData();
  }

  async loadData(): Promise<void> {
    this.loading = true;
    this.errorMsg = '';
    const result = this.keyword.length > 0
      ? await videoApi.searchVideos(this.keyword)
      : await videoApi.getRecommendFeed();
    if (result.isSuccess() && result.data) {
      this.videos = result.data.list.slice();
    } else {
      this.errorMsg = result.message;
    }
    this.loading = false;
  }

  build() {
    Column() {
      AppBar({ title: '发现' })

      Row({ space: 8 }) {
        TextInput({ placeholder: '搜索视频、用户或话题', text: this.keyword })
          .height(40)
          .layoutWeight(1)
          .onChange((value: string) => {
            this.keyword = value;
          })
          .onSubmit(() => {
            this.loadData();
          })
        Button('搜索')
          .height(38)
          .onClick(() => {
            this.loadData();
          })
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 8, bottom: 8 })

      Scroll() {
        Row({ space: 16 }) {
          ForEach(DISCOVER_TABS, (tab: { id: number; name: string; key: string; icon: string }) => {
            Text(tab.name)
              .fontSize(14)
              .fontColor(tab.id === this.activeTab ? '#FFFF4080' : '#FF666666')
              .fontWeight(tab.id === this.activeTab ? FontWeight.Bold : FontWeight.Normal)
              .onClick(() => {
                this.activeTab = tab.id;
              })
          }, (tab: { id: number; name: string; key: string; icon: string }) => `${tab.id}`)
        }
        .padding({ left: 16, right: 16 })
      }
      .scrollable(ScrollDirection.Horizontal)
      .width('100%')

      if (this.loading) {
        LoadingState({ state: LoadState.LOADING })
      } else if (this.errorMsg.length > 0) {
        LoadingState({
          state: LoadState.ERROR,
          message: this.errorMsg,
          onRetry: () => {
            this.loadData();
          }
        })
      } else if (this.videos.length === 0) {
        LoadingState({ state: LoadState.EMPTY })
      } else {
        Grid() {
          ForEach(this.videos, (item: Video) => {
            GridItem() {
              VideoCard({
                video: item,
                onItemClick: (video: Video) => {
                  router.pushUrl({
                    url: 'pages/VideoDetailPage',
                    params: { videoId: video.id }
                  });
                }
              })
            }
          }, (item: Video) => item.id)
        }
        .columnsTemplate('1fr 1fr')
        .columnsGap(4)
        .rowsGap(4)
        .layoutWeight(1)
        .width('100%')
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFFFF')
  }
}
