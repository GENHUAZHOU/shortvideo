import router from '@ohos.router';
import { promptAction } from '@kit.ArkUI';
import authApi from '../api/AuthApi';
import AuthUtil from '../utils/AuthUtil';
import { AppBar } from '../components/AppBar';

// 登录页：手机号 + 短信验证码
@Entry
@Component
struct LoginPage {
  @State phone: string = '';
  @State code: string = '';
  @State countdown: number = 0;
  @State loading: boolean = false;
  @State errorMsg: string = '';
  private timer: number = -1;

  aboutToDisappear(): void {
    if (this.timer !== -1) {
      clearInterval(this.timer);
    }
  }

  private validPhone(): boolean {
    return /^1\d{10}$/.test(this.phone);
  }

  private async sendCode(): Promise<void> {
    if (!this.validPhone()) {
      promptAction.showToast({ message: '请输入正确的手机号' });
      return;
    }
    const result = await authApi.sendSmsCode(this.phone);
    if (!result.isSuccess()) {
      promptAction.showToast({ message: result.message });
      return;
    }
    this.countdown = 60;
    this.timer = setInterval(() => {
      this.countdown -= 1;
      if (this.countdown <= 0) {
        clearInterval(this.timer);
      }
    }, 1000);
  }

  private async doLogin(): Promise<void> {
    if (!this.validPhone() || this.code.length !== 6) {
      promptAction.showToast({ message: '请填写手机号和6位验证码' });
      return;
    }
    this.loading = true;
    this.errorMsg = '';
    const result = await authApi.loginBySms(this.phone, this.code);
    this.loading = false;
    if (result.isSuccess() && result.data) {
      await AuthUtil.saveLogin(result.data.token, result.data.user);
      router.replaceUrl({ url: 'pages/Index' });
    } else {
      this.errorMsg = result.message;
      promptAction.showToast({ message: result.message });
    }
  }

  build() {
    Column() {
      AppBar({ title: '登录', showBack: false })
      Column({ space: 20 }) {
        Text('欢迎使用短视频')
          .fontSize(26)
          .fontWeight(FontWeight.Bold)

        TextInput({ placeholder: '请输入手机号', text: this.phone })
          .height(48)
          .maxLength(11)
          .onChange((value: string) => {
            this.phone = value;
          })

        Row({ space: 8 }) {
          TextInput({ placeholder: '请输入验证码', text: this.code })
            .height(48)
            .layoutWeight(1)
            .maxLength(6)
            .onChange((value: string) => {
              this.code = value;
            })
          Button(this.countdown > 0 ? `${this.countdown}s` : '获取验证码')
            .height(44)
            .enabled(this.countdown === 0)
            .onClick(() => {
              this.sendCode();
            })
        }
        .width('100%')

        if (this.errorMsg.length > 0) {
          Text(this.errorMsg)
            .fontSize(12)
            .fontColor('#FFFF0000')
        }

        Button(this.loading ? '登录中...' : '登录')
          .width('100%')
          .height(48)
          .enabled(!this.loading)
          .onClick(() => {
            this.doLogin();
          })

        Text('登录即表示同意用户协议与隐私政策')
          .fontSize(12)
          .fontColor('#FFAAAAAA')
      }
      .width('100%')
      .padding({ left: 24, right: 24, top: 40 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#FFFFFFFF')
  }
}
