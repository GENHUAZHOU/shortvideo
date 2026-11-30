import { Video } from '../models/Video';
import { DateUtil } from '../utils/DateUtil';

// 视频右侧互动栏：点赞 / 评论 / 收藏 / 分享
@Component
export struct InteractionBar {
  @Prop video: Video;
  onLike: () => void = () => {};
  onComment: () => void = () => {};
  onCollect: () => void = () => {};
  onShare: () => void = () => {};

  @Builder
  ActionButton(label: string, count: number, active: boolean, onClick: () => void) {
    Column({ space: 4 }) {
      Text(label)
        .fontSize(20)
        .fontColor(active ? '#FFFF4080' : '#FFFFFFFF')
        .fontWeight(FontWeight.Bold)
      Text(DateUtil.formatCount(count))
        .fontSize(11)
        .fontColor('#FFFFFFFF')
    }
    .onClick(onClick)
  }

  build() {
    Column({ space: 20 }) {
      this.ActionButton(this.video.liked ? '已赞' : '点赞', this.video.likeCount, this.video.liked, this.onLike)
      this.ActionButton('评论', this.video.commentCount, false, this.onComment)
      this.ActionButton(this.video.collected ? '已藏' : '收藏', this.video.collectCount, this.video.collected, this.onCollect)
      this.ActionButton('分享', this.video.shareCount, false, this.onShare)
    }
    .alignItems(HorizontalAlign.Center)
  }
}
