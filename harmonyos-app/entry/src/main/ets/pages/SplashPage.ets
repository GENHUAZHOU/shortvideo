import router from '@ohos.router';
import { Constants } from '../common/Constants';
import AuthUtil from '../utils/AuthUtil';

// 启动页：展示品牌与进度，按登录态跳转
@Entry
@Component
struct SplashPage {
  @State progress: number = 0;
  private timer: number = -1;

  aboutToAppear(): void {
    this.timer = setInterval(() => {
      this.progress += 10;
      if (this.progress >= 100) {
        clearInterval(this.timer);
        this.navigateNext();
      }
    }, Constants.SPLASH_DELAY_MS / 10);
  }

  aboutToDisappear(): void {
    if (this.timer !== -1) {
      clearInterval(this.timer);
    }
  }

  private navigateNext(): void {
    router.replaceUrl({
      url: AuthUtil.isLoggedIn() ? 'pages/Index' : 'pages/LoginPage'
    });
  }

  build() {
    Column({ space: 24 }) {
      Text('短视频')
        .fontSize(40)
        .fontWeight(FontWeight.Bold)
        .fontColor('#FFFF4080')
      Text('记录每一刻精彩')
        .fontSize(14)
        .fontColor('#FF999999')
      Progress({ value: this.progress, total: 100, type: ProgressType.Linear })
        .width('60%')
        .color('#FFFF4080')
    }
    .width('100%')
    .height('100%')
    .justifyContent(FlexAlign.Center)
    .backgroundColor('#FFFFFFFF')
  }
}
