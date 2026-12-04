import router from '@ohos.router';
import { Video } from '../models/Video';
import { FeedTab } from '../models/FeedTab';
import { FeedViewModel } from '../viewmodels/FeedViewModel';
import { VideoCard } from '../components/VideoCard';
import { LoadingState, LoadState } from '../components/LoadingState';

// 首页：Tab 由服务端一级分类动态下发，支持左右滚动
@Entry
@Component
struct Index {
  @State vm: FeedViewModel = new FeedViewModel();
  @State refreshing: boolean = false;

  aboutToAppear(): void {
    this.vm.loadTabs();
  }

  @Builder
  FeedList(tab: number) {
    Refresh({ refreshing: this.refreshing }) {
      List({ space: 8 }) {
        ForEach(this.vm.videos, (item: Video) => {
          ListItem() {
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

        if (this.vm.isLoading && this.vm.videos.length === 0) {
          ListItem() {
            LoadingState({ state: LoadState.LOADING })
          }
        } else if (this.vm.errorMsg.length > 0 && this.vm.videos.length === 0) {
          ListItem() {
            LoadingState({
              state: LoadState.ERROR,
              message: this.vm.errorMsg,
              onRetry: () => {
                this.vm.loadFeed(tab, true);
              }
            })
          }
        }
      }
      .width('100%')
      .onReachEnd(() => {
        this.vm.loadMore(tab);
      })
    }
    .width('100%')
    .onRefreshing(() => {
      this.refreshing = true;
      this.vm.loadFeed(tab, true).then(() => {
        this.refreshing = false;
      });
    })
  }

  @Builder
  BottomNav() {
    Row() {
      Column({ space: 2 }) {
        Text('首页').fontSize(12).fontColor('#FFFF4080')
      }
      .layoutWeight(1)
      Column({ space: 2 }) {
        Text('发现').fontSize(12).fontColor('#FF888888')
      }
      .layoutWeight(1)
      .onClick(() => {
        router.pushUrl({ url: 'pages/DiscoverPage' });
      })
      Column({ space: 2 }) {
        Text('+').fontSize(22).fontColor('#FF222222')
        Text('发布').fontSize(12).fontColor('#FF888888')
      }
      .layoutWeight(1)
      .onClick(() => {
        router.pushUrl({ url: 'pages/PublishPage' });
      })
      Column({ space: 2 }) {
        Text('消息').fontSize(12).fontColor('#FF888888')
      }
      .layoutWeight(1)
      .onClick(() => {
        router.pushUrl({ url: 'pages/MessagePage' });
      })
      Column({ space: 2 }) {
        Text('我的').fontSize(12).fontColor('#FF888888')
      }
      .layoutWeight(1)
      .onClick(() => {
        router.pushUrl({ url: 'pages/ProfilePage' });
      })
    }
    .width('100%')
    .height(56)
    .padding({ bottom: 4 })
    .backgroundColor('#FFFFFFFF')
    .border({ width: { top: 1 }, color: '#FFEEEEEE' })
  }

  build() {
    Column() {
      Row() {
        Text('短视频')
          .fontSize(20)
          .fontWeight(FontWeight.Bold)
          .fontColor('#FFFF4080')
        Blank()
        Text('搜索')
          .fontSize(14)
          .fontColor('#FF888888')
          .onClick(() => {
            router.pushUrl({ url: 'pages/DiscoverPage' });
          })
      }
      .width('100%')
      .height(48)
      .padding({ left: 16, right: 16 })
      .backgroundColor('#FFFFFFFF')

      Tabs({ barPosition: BarPosition.Start }) {
        ForEach(this.vm.tabs, (tabItem: FeedTab, index: number) => {
          TabContent() {
            this.FeedList(index)
          }
          .tabBar(tabItem.name)
        }, (tabItem: FeedTab) => tabItem.key)
      }
      .barMode(BarMode.Scrollable)
      .layoutWeight(1)
      .width('100%')
      .onChange((index: number) => {
        this.vm.loadFeed(index, true);
      })

      this.BottomNav()
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFF7F7F7')
  }
}
