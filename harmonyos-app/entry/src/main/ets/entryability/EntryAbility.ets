import UIAbility from '@ohos.app.ability.UIAbility';
import Want from '@ohos.app.ability.Want';
import AbilityConstant from '@ohos.app.ability.AbilityConstant';
import hilog from '@ohos.hilog';
import window from '@ohos.window';
import { BusinessError } from '@kit.BasicServicesKit';
import { StorageUtil } from '../utils/StorageUtil';
import { AuthUtil } from '../utils/AuthUtil';

const DOMAIN: number = 0x0000;
const TAG: string = 'EntryAbility';

// 应用唯一 UIAbility：初始化全局存储与登录态，加载启动页
export default class EntryAbility extends UIAbility {
  onCreate(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onCreate');
    StorageUtil.init(this.context);
    StorageUtil.initDb(this.context);
    AuthUtil.init(this.context);
  }

  onNewWant(want: Want, launchParam: AbilityConstant.LaunchParam): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onNewWant');
    // 处理系统分享回调：可将 want 中的视频/文本带入发布页
    if (want.action === 'ohos.want.action.sendData') {
      AppStorage.setOrCreate('shareWant', want);
    }
  }

  onDestroy(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onDestroy');
    StorageUtil.release();
  }

  onWindowStageCreate(windowStage: window.WindowStage): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onWindowStageCreate');
    windowStage.loadContent('pages/SplashPage', (err: BusinessError) => {
      if (err.code) {
        hilog.error(DOMAIN, TAG, 'loadContent failed, code: %{public}d', err.code);
        return;
      }
      hilog.info(DOMAIN, TAG, 'loadContent succeeded');
    });
    // 强制竖屏，短视频场景统一体验
    windowStage.getMainWindowSync().setWindowLayoutFullScreen(true);
  }

  onWindowStageDestroy(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onWindowStageDestroy');
  }

  onForeground(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onForeground');
  }

  onBackground(): void {
    hilog.info(DOMAIN, TAG, 'EntryAbility onBackground');
  }
}
