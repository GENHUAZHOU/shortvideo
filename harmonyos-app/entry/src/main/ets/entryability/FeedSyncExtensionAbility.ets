import { WorkSchedulerExtensionAbility } from '@kit.BackgroundTasksKit';
import hilog from '@ohos.hilog';

const DOMAIN: number = 0x0000;
const TAG: string = 'FeedSyncExtension';

// ExtensionAbility：后台定时预加载推荐流，配合 workScheduler 使用
export default class FeedSyncExtensionAbility extends WorkSchedulerExtensionAbility {
  onCreate(): void {
    hilog.info(DOMAIN, TAG, 'FeedSyncExtensionAbility onCreate');
  }

  onWorkStart(workInfo: WorkSchedulerExtensionAbility.WorkSchedulerInfo): void {
    hilog.info(DOMAIN, TAG, 'onWorkStart, workId: %{public}d', workInfo.workId);
    // 此处可触发 FeedViewModel 的后台预加载逻辑
  }

  onWorkStop(workInfo: WorkSchedulerExtensionAbility.WorkSchedulerInfo): void {
    hilog.info(DOMAIN, TAG, 'onWorkStop, workId: %{public}d', workInfo.workId);
  }

  onDestroy(): void {
    hilog.info(DOMAIN, TAG, 'FeedSyncExtensionAbility onDestroy');
  }
}
