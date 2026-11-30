import router from '@ohos.router';
import { promptAction } from '@kit.ArkUI';
import { Video } from '../models/Video';
import videoApi from '../api/VideoApi';
import { InteractionBar } from '../components/InteractionBar';
import { CommentSheet } from '../components/CommentSheet';
import { DateUtil } from '../utils/DateUtil';

// 视频详情页：全屏播放 + 互动操作 + 评论抽屉
@Entry
@Component
struct VideoDetailPage {
  @State videoId: string = '';
  @State video: Video | null = null;
  @State showComments: boolean = false;
  @State errorMsg: string = '';

  aboutToAppear(): void {
    const params = router.getParams() as Record<string, Object>;
    if (params && params['videoId']) {
      this.videoId = params['videoId'] as string;
    }
    this.loadDetail();
  }

  async loadDetail(): Promise<void> {
    const result = await videoApi.getVideoDetail(this.videoId);
    if (result.isSuccess() && result.data) {
      this.video = result.data;
    } else {
      this.errorMsg = result.message;
    }
  }

  async toggleLike(): Promise<void> {
    const current = this.video;
    if (!current) {
      return;
    }
    const previous = current.liked;
    current.liked = !previous;
    current.likeCount += previous ? -1 : 1;
    this.video = Object.assign({}, current);
    const result = await videoApi.likeVideo(current.id, current.liked);
    if (!result.isSuccess()) {
      current.liked = previous;
      current.likeCount += previous ? 1 : -1;
      this.video = Object.assign({}, current);
    }
  }

  async toggleCollect(): Promise<void> {
    const current = this.video;
    if (!current) {
      return;
    }
    const previous = current.collected;
    current.collected = !previous;
    current.collectCount += previous ? -1 : 1;
    this.video = Object.assign({}, current);
    await videoApi.collectVideo(current.id, current.collected);
  }

  async shareVideo(): Promise<void> {
    const current = this.video;
    if (!current) {
      return;
    }
    await videoApi.shareVideo(current.id);
    promptAction.showToast({ message: '分享链接已复制' });
  }

  build() {
    Stack({ alignContent: Alignment.Bottom }) {
      if (this.video) {
        Video({
          src: this.video.playUrl,
          previewUri: this.video.coverUrl
        })
          .width('100%')
          .height('100%')
          .objectFit(ImageFit.Cover)
          .autoPlay(true)
          .loop(true)
          .controls(false)
          .onClick(() => {
            if (this.showComments) {
              this.showComments = false;
            }
          })
      } else {
        Column() {
          Text(this.errorMsg.length > 0 ? this.errorMsg : '视频加载中...')
            .fontSize(14)
            .fontColor('#FFCCCCCC')
        }
        .width('100%')
        .height('100%')
        .justifyContent(FlexAlign.Center)
      }

      Row() {
        Text('<')
          .fontSize(28)
          .fontColor('#FFFFFFFF')
          .width(40)
          .onClick(() => {
            router.back();
          })
        Blank()
        Text('详情')
          .fontSize(16)
          .fontColor('#FFFFFFFF')
        Blank()
        Text('...')
          .fontSize(20)
          .fontColor('#FFFFFFFF')
          .width(40)
      }
      .width('100%')
      .height(56)
      .padding({ left: 12, right: 12 })
      .position({ x: 0, y: 0 })

      if (this.video) {
        Row({ space: 12 }) {
          Column({ space: 8 }) {
            Text(`@${this.video.author.nickname}`)
              .fontSize(16)
              .fontWeight(FontWeight.Bold)
              .fontColor('#FFFFFFFF')
            Text(this.video.desc)
              .fontSize(14)
              .fontColor('#FFFFFFFF')
              .maxLines(2)
              .textOverflow({ overflow: TextOverflow.Ellipsis })
            Text(DateUtil.relativeTime(this.video.createdAt))
              .fontSize(11)
              .fontColor('#FFCCCCCC')
          }
          .alignItems(HorizontalAlign.Start)
          .layoutWeight(1)

          InteractionBar({
            video: this.video,
            onLike: () => {
              this.toggleLike();
            },
            onComment: () => {
              this.showComments = true;
            },
            onCollect: () => {
              this.toggleCollect();
            },
            onShare: () => {
              this.shareVideo();
            }
          })
        }
        .width('100%')
        .padding({ left: 16, right: 16, bottom: 24 })
        .alignItems(VerticalAlign.End)
      }

      if (this.showComments) {
        CommentSheet({
          visible: $showComments,
          videoId: this.videoId
        })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FF000000')
  }
}
