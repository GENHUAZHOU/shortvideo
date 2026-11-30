import router from '@ohos.router';

// 通用顶部导航栏：返回按钮 + 标题 + 右侧自定义插槽
@Component
export struct AppBar {
  @Prop title: string = '';
  @Prop showBack: boolean = true;
  @BuilderParam rightSlot: () => void = this.defaultRight;

  @Builder
  defaultRight() {
  }

  build() {
    Row({ space: 12 }) {
      if (this.showBack) {
        Text('<')
          .fontSize(24)
          .fontColor('#FF222222')
          .width(32)
          .textAlign(TextAlign.Center)
          .onClick(() => {
            router.back();
          })
      }
      Text(this.title)
        .fontSize(18)
        .fontWeight(FontWeight.Bold)
        .fontColor('#FF222222')
        .layoutWeight(1)
      this.rightSlot()
    }
    .width('100%')
    .height(52)
    .padding({ left: 12, right: 12 })
    .backgroundColor('#FFFFFFFF')
  }
}
