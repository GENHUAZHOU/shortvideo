// 列表通用状态视图：加载中 / 空数据 / 加载失败
export enum LoadState {
  LOADING = 0,
  EMPTY = 1,
  ERROR = 2
}

@Component
export struct LoadingState {
  @Prop state: LoadState = LoadState.LOADING;
  @Prop message: string = '';
  onRetry: () => void = () => {};

  build() {
    Column({ space: 12 }) {
      if (this.state === LoadState.LOADING) {
        Progress({ value: 0, type: ProgressType.Ring })
          .width(36)
          .height(36)
          .color('#FFFF4080')
        Text('正在加载...')
          .fontSize(13)
          .fontColor('#FF999999')
      } else if (this.state === LoadState.EMPTY) {
        Text('暂无内容')
          .fontSize(14)
          .fontColor('#FF999999')
      } else {
        Text(this.message.length > 0 ? this.message : '加载失败')
          .fontSize(14)
          .fontColor('#FF999999')
        Button('重试')
          .fontSize(13)
          .height(32)
          .onClick(() => {
            this.onRetry();
          })
      }
    }
    .width('100%')
    .height(140)
    .justifyContent(FlexAlign.Center)
  }
}
