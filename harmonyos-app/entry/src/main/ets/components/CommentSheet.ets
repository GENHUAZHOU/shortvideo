import { Comment } from '../models/Comment';
import { DateUtil } from '../utils/DateUtil';
import videoApi from '../api/VideoApi';

// 评论抽屉：评论列表 + 输入框，视频详情页以遮罩方式展示
@Component
export struct CommentSheet {
  @Link visible: boolean;
  @Prop videoId: string = '';
  @State comments: Comment[] = [];
  @State inputText: string = '';
  @State loading: boolean = false;

  aboutToAppear(): void {
    this.loadComments();
  }

  private async loadComments(): Promise<void> {
    this.loading = true;
    const result = await videoApi.getComments(this.videoId);
    if (result.isSuccess() && result.data) {
      this.comments = result.data.list.slice();
    }
    this.loading = false;
  }

  private async sendComment(): Promise<void> {
    const content = this.inputText.trim();
    if (content.length === 0) {
      return;
    }
    const result = await videoApi.postComment(this.videoId, content);
    if (result.isSuccess() && result.data) {
      this.comments = [result.data].concat(this.comments);
      this.inputText = '';
    }
  }

  build() {
    if (this.visible) {
      Column() {
        Row() {
          Text(`评论 ${this.comments.length}`)
            .fontSize(16)
            .fontWeight(FontWeight.Bold)
          Blank()
          Text('关闭')
            .fontSize(14)
            .fontColor('#FF999999')
            .onClick(() => {
              this.visible = false;
            })
        }
        .width('100%')
        .padding({ left: 16, right: 16, top: 12, bottom: 12 })

        if (this.loading) {
          Progress({ value: 0, type: ProgressType.Ring })
            .width(32)
            .height(32)
        } else {
          List({ space: 12 }) {
            ForEach(this.comments, (item: Comment) => {
              ListItem() {
                Row({ space: 10 }) {
                  Image(item.user.avatar)
                    .width(32)
                    .height(32)
                    .borderRadius(16)
                    .backgroundColor('#FFDDDDDD')
                  Column({ space: 4 }) {
                    Text(item.user.nickname)
                      .fontSize(13)
                      .fontColor('#FF888888')
                    Text(item.content)
                      .fontSize(14)
                      .fontColor('#FF222222')
                    Text(DateUtil.relativeTime(item.createdAt))
                      .fontSize(11)
                      .fontColor('#FFBBBBBB')
                  }
                  .alignItems(HorizontalAlign.Start)
                  .layoutWeight(1)
                }
                .width('100%')
                .alignItems(VerticalAlign.Top)
              }
            }, (item: Comment) => item.id)
          }
          .layoutWeight(1)
          .width('100%')
        }

        Row({ space: 8 }) {
          TextInput({ text: this.inputText, placeholder: '说点什么...' })
            .layoutWeight(1)
            .height(40)
            .onChange((value: string) => {
              this.inputText = value;
            })
          Button('发送')
            .height(36)
            .onClick(() => {
              this.sendComment();
            })
        }
        .width('100%')
        .padding(12)
      }
      .width('100%')
      .height('60%')
      .backgroundColor('#FFFFFFFF')
      .borderRadius({ topLeft: 16, topRight: 16 })
      .shadow({ radius: 12, color: '#33000000', offsetY: -4 })
      .padding({ bottom: 12 })
    }
  }
}
