import router from '@ohos.router';
import { promptAction } from '@kit.ArkUI';
import { PublishState } from '../common/Constants';
import { PublishViewModel } from '../viewmodels/PublishViewModel';
import { AppBar } from '../components/AppBar';

// 发布页：选择/拍摄视频、填写描述与话题、上传发布
@Entry
@Component
struct PublishPage {
  @State vm: PublishViewModel = new PublishViewModel();

  private async finish(): Promise<void> {
    const ok = await this.vm.publish();
    if (ok) {
      promptAction.showToast({ message: '发布成功' });
      this.vm.reset();
      router.back();
    }
  }

  build() {
    Column() {
      AppBar({ title: '发布视频' })

      Scroll() {
        Column({ space: 16 }) {
          Stack({ alignContent: Alignment.Bottom }) {
            if (this.vm.videoUri.length > 0) {
              Video({ src: this.vm.videoUri })
                .width('100%')
                .height(280)
                .objectFit(ImageFit.Cover)
                .controls(true)
            } else {
              Column({ space: 8 }) {
                Text('+')
                  .fontSize(48)
                  .fontColor('#FFCCCCCC')
                Text('尚未选择视频')
                  .fontSize(14)
                  .fontColor('#FF999999')
              }
              .width('100%')
              .height(280)
              .justifyContent(FlexAlign.Center)
              .backgroundColor('#FFF2F2F2')
              .borderRadius(8)
            }
          }
          .width('100%')

          Row({ space: 12 }) {
            Button('从相册选择')
              .layoutWeight(1)
              .onClick(() => {
                this.vm.selectVideo();
              })
            Button('拍摄视频')
              .layoutWeight(1)
              .onClick(() => {
                this.vm.takeVideo();
              })
          }
          .width('100%')

          TextArea({ placeholder: '添加视频描述，让更多人看到...', text: this.vm.desc })
            .width('100%')
            .height(100)
            .fontSize(14)
            .onChange((value: string) => {
              this.vm.desc = value;
            })

          Column({ space: 8 }) {
            Text('添加话题')
              .fontSize(14)
              .fontColor('#FF666666')
            Row({ space: 8 }) {
              ForEach(this.vm.topics, (topic: string) => {
                Text(`#${topic}`)
                  .fontSize(13)
                  .fontColor('#FFFF4080')
                  .padding({ left: 8, right: 8, top: 4, bottom: 4 })
                  .backgroundColor('#FFFFF0F4')
                  .borderRadius(12)
                  .onClick(() => {
                    this.vm.removeTopic(topic);
                  })
              }, (topic: string) => topic)
            }
            Row({ space: 8 }) {
              TextInput({ placeholder: '输入话题名称' })
                .layoutWeight(1)
                .height(38)
                .onSubmit((value: string) => {
                  this.vm.addTopic(value);
                })
              Button('添加')
                .height(36)
                .onClick(() => {
                  this.vm.addTopic('#新话题');
                })
            }
          }
          .width('100%')
          .alignItems(HorizontalAlign.Start)

          if (this.vm.state === PublishState.UPLOADING) {
            Column({ space: 6 }) {
              Progress({ value: this.vm.progress, total: 100, type: ProgressType.Linear })
                .width('100%')
              Text(`上传中 ${this.vm.progress}%`)
                .fontSize(12)
                .fontColor('#FF888888')
            }
            .width('100%')
          }

          if (this.vm.errorMsg.length > 0) {
            Text(this.vm.errorMsg)
              .fontSize(12)
              .fontColor('#FFFF0000')
          }

          Button(this.vm.state === PublishState.UPLOADING ? '发布中...' : '发布')
            .width('100%')
            .height(48)
            .enabled(this.vm.state !== PublishState.UPLOADING)
            .onClick(() => {
              this.finish();
            })
        }
        .width('100%')
        .padding(16)
      }
      .layoutWeight(1)
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFFFF')
  }
}
