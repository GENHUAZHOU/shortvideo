import router from '@ohos.router';
import { Video } from '../models/Video';
import { PROFILE_TABS } from '../models/FeedTab';
import { ProfileViewModel } from '../viewmodels/ProfileViewModel';
import { AppBar } from '../components/AppBar';
import { VideoCard } from '../components/VideoCard';
import { DateUtil } from '../utils/DateUtil';

// 个人主页：资料头图 + 作品/喜欢/收藏切换
@Entry
@Component
struct ProfilePage {
  @State vm: ProfileViewModel = new ProfileViewModel();
  @State userId: string = '';
  @State isSelf: boolean = true;

  aboutToAppear(): void {
    const params = router.getParams() as Record<string, Object>;
    if (params && params['userId']) {
      this.userId = params['userId'] as string;
      this.isSelf = false;
    } else {
      const user = this.vm.currentUser();
      this.userId = user ? user.id : '';
    }
    this.vm.loadProfile(this.userId);
  }

  private currentList(): Video[] {
    if (this.vm.currentTab === 1) {
      return this.vm.liked;
    }
    if (this.vm.currentTab === 2) {
      return this.vm.collected;
    }
    return this.vm.works;
  }

  @Builder
  creatorEntry() {
    Text('创作者中心 >')
      .fontSize(12)
      .fontColor('#FFFF4080')
      .onClick(() => {
        router.pushUrl({ url: 'pages/CreatorPage' });
      })
  }

  @Builder
  StatItem(label: string, value: number) {
    Column({ space: 4 }) {
      Text(DateUtil.formatCount(value))
        .fontSize(16)
        .fontWeight(FontWeight.Bold)
        .fontColor('#FF222222')
      Text(label)
        .fontSize(12)
        .fontColor('#FF999999')
    }
  }

  build() {
    Column() {
      AppBar({
        title: '个人主页',
        rightSlot: this.creatorEntry
      })

      Scroll() {
        Column({ space: 12 }) {
          Row({ space: 16 }) {
            Image(this.vm.user ? this.vm.user.avatar : '')
              .width(64)
              .height(64)
              .borderRadius(32)
              .backgroundColor('#FFEEEEEE')
            Column({ space: 6 }) {
              Text(this.vm.user ? this.vm.user.nickname : '加载中...')
                .fontSize(18)
                .fontWeight(FontWeight.Bold)
              Text(this.vm.user ? this.vm.user.signature : '')
                .fontSize(12)
                .fontColor('#FF999999')
            }
            .alignItems(HorizontalAlign.Start)
            .layoutWeight(1)

            if (!this.isSelf) {
              Button(this.vm.following ? '已关注' : '+ 关注')
                .height(34)
                .fontSize(13)
                .onClick(() => {
                  this.vm.toggleFollow();
                })
            }
          }
          .width('100%')
          .padding({ left: 16, right: 16 })

          Row({ space: 0 }) {
            this.StatItem('作品', this.vm.user ? this.vm.user.worksCount : 0)
              .layoutWeight(1)
            this.StatItem('粉丝', this.vm.user ? this.vm.user.followerCount : 0)
              .layoutWeight(1)
            this.StatItem('关注', this.vm.user ? this.vm.user.followingCount : 0)
              .layoutWeight(1)
            this.StatItem('获赞', this.vm.user ? this.vm.user.likeCount : 0)
              .layoutWeight(1)
          }
          .width('100%')
          .padding({ left: 16, right: 16 })

          Tabs({ barPosition: BarPosition.Start }) {
            ForEach(PROFILE_TABS, (tab: { id: number; name: string; key: string; icon: string }) => {
              TabContent() {
                Grid() {
                  ForEach(this.currentList(), (item: Video) => {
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
                .width('100%')
              }
              .tabBar(tab.name)
            }, (tab: { id: number; name: string; key: string; icon: string }) => `${tab.id}`)
          }
          .width('100%')
          .onChange((index: number) => {
            this.vm.loadTab(index);
          })
        }
        .width('100%')
      }
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFFFF')
  }
}
