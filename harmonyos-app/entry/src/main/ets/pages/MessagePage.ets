import { promptAction } from '@kit.ArkUI';
import { Message } from '../models/User';
import userApi from '../api/UserApi';
import { DateUtil } from '../utils/DateUtil';
import { AppBar } from '../components/AppBar';
import { LoadingState, LoadState } from '../components/LoadingState';

// 消息通知页：系统通知 / 互动消息列表
@Entry
@Component
struct MessagePage {
  @State messages: Message[] = [];
  @State loading: boolean = true;
  @State errorMsg: string = '';

  aboutToAppear(): void {
    this.loadMessages();
  }

  async loadMessages(): Promise<void> {
    this.loading = true;
    const result = await userApi.getMessages();
    if (result.isSuccess() && result.data) {
      this.messages = result.data.list.slice();
    } else {
      this.errorMsg = result.message;
    }
    this.loading = false;
  }

  private async openMessage(index: number): Promise<void> {
    const item = this.messages[index];
    if (!item || item.read) {
      return;
    }
    await userApi.markMessageRead(item.id);
    item.read = true;
    this.messages = this.messages.slice();
    promptAction.showToast({ message: item.content });
  }

  build() {
    Column() {
      AppBar({ title: '消息' })

      if (this.loading) {
        LoadingState({ state: LoadState.LOADING })
      } else if (this.errorMsg.length > 0) {
        LoadingState({
          state: LoadState.ERROR,
          message: this.errorMsg,
          onRetry: () => {
            this.loadMessages();
          }
        })
      } else if (this.messages.length === 0) {
        LoadingState({ state: LoadState.EMPTY })
      } else {
        List({ space: 0 }) {
          ForEach(this.messages, (item: Message, index: number) => {
            ListItem() {
              Row({ space: 12 }) {
                Image(item.avatar)
                  .width(44)
                  .height(44)
                  .borderRadius(22)
                  .backgroundColor('#FFEEEEEE')
                Column({ space: 4 }) {
                  Row() {
                    Text(item.title)
                      .fontSize(14)
                      .fontWeight(FontWeight.Bold)
                    Blank()
                    if (!item.read) {
                      Circle({ width: 8, height: 8 }).fill('#FFFF4080')
                    }
                  }
                  .width('100%')
                  Text(item.content)
                    .fontSize(13)
                    .fontColor('#FF666666')
                    .maxLines(1)
                    .textOverflow({ overflow: TextOverflow.Ellipsis })
                  Text(DateUtil.relativeTime(item.createdAt))
                    .fontSize(11)
                    .fontColor('#FFBBBBBB')
                }
                .alignItems(HorizontalAlign.Start)
                .layoutWeight(1)
              }
              .width('100%')
              .padding({ left: 16, right: 16, top: 12, bottom: 12 })
            }
            .onClick(() => {
              this.openMessage(index);
            })
          }, (item: Message) => item.id)
        }
        .width('100%')
        .layoutWeight(1)
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFFFF')
  }
}
