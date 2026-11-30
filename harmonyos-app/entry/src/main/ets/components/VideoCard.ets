import { Video } from '../models/Video';
import { DateUtil } from '../utils/DateUtil';

// 通用视频卡片：封面 + 时长 + 标题 + 作者与热度
@Component
export struct VideoCard {
  @Prop video: Video;
  onItemClick: (video: Video) => void = () => {};

  build() {
    Column({ space: 8 }) {
      Stack({ alignContent: Alignment.BottomEnd }) {
        Image(this.video.coverUrl)
          .width('100%')
          .height(180)
          .objectFit(ImageFit.Cover)
          .borderRadius(8)
          .backgroundColor('#FFE5E5E5')
        Text(DateUtil.formatDuration(this.video.duration))
          .fontSize(11)
          .fontColor('#FFFFFFFF')
          .backgroundColor('#99000000')
          .borderRadius(4)
          .padding({ left: 6, right: 6, top: 2, bottom: 2 })
          .margin(8)
      }
      .width('100%')

      Text(this.video.title)
        .fontSize(14)
        .fontColor('#FF222222')
        .maxLines(2)
        .textOverflow({ overflow: TextOverflow.Ellipsis })
        .width('100%')
        .textAlign(TextAlign.Start)

      Row({ space: 6 }) {
        Text(this.video.author.nickname)
          .fontSize(12)
          .fontColor('#FF999999')
        Text('·')
          .fontSize(12)
          .fontColor('#FF999999')
        Text(`${DateUtil.formatCount(this.video.likeCount)}赞`)
          .fontSize(12)
          .fontColor('#FF999999')
      }
      .width('100%')
    }
    .width('100%')
    .padding(8)
    .onClick(() => {
      this.onItemClick(this.video);
    })
  }
}
