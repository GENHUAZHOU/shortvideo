import { preferences, relationalStore } from '@kit.ArkData';
import { BusinessError } from '@kit.BasicServicesKit';
import common from '@ohos.app.ability.common';
import { Constants } from '../common/Constants';

const CREATE_TABLE_SQL: string =
  'CREATE TABLE IF NOT EXISTS cached_video (id TEXT PRIMARY KEY, title TEXT, cover_url TEXT, play_url TEXT, created_at INTEGER)';

// 本地存储：preferences 保存轻量配置，relationalStore 缓存视频列表
class StorageUtilImpl {
  private pref: preferences.Preferences | null = null;
  private rdb: relationalStore.RdbStore | null = null;

  init(context: common.Context): void {
    try {
      this.pref = preferences.getPreferencesSync(context, { name: Constants.PREFS_NAME });
    } catch (error) {
      const err = error as BusinessError;
      console.error(`[StorageUtil] init preferences failed: ${err.code}`);
    }
  }

  initDb(context: common.Context): void {
    relationalStore.getRdbStore(context, {
      name: Constants.DB_NAME,
      securityLevel: relationalStore.SecurityLevel.S1
    }, (err: BusinessError, store: relationalStore.RdbStore) => {
      if (err) {
        console.error(`[StorageUtil] init rdb failed: ${err.code}`);
        return;
      }
      this.rdb = store;
      store.executeSql(CREATE_TABLE_SQL).catch((e: BusinessError) => {
        console.error(`[StorageUtil] create table failed: ${e.code}`);
      });
    });
  }

  getStringSync(key: string, defaultValue: string = ''): string {
    return this.pref ? this.pref.getSync(key, defaultValue) as string : defaultValue;
  }

  async setString(key: string, value: string): Promise<void> {
    if (!this.pref) {
      return;
    }
    await this.pref.put(key, value);
    await this.pref.flush();
  }

  async getNumber(key: string, defaultValue: number = 0): Promise<number> {
    return this.pref ? this.pref.get(key, defaultValue) as number : defaultValue;
  }

  async setNumber(key: string, value: number): Promise<void> {
    await this.setString(key, JSON.stringify(value));
  }

  async getBoolean(key: string, defaultValue: boolean = false): Promise<boolean> {
    return this.pref ? this.pref.get(key, defaultValue) as boolean : defaultValue;
  }

  async setBoolean(key: string, value: boolean): Promise<void> {
    if (!this.pref) {
      return;
    }
    await this.pref.put(key, value);
    await this.pref.flush();
  }

  async remove(key: string): Promise<void> {
    if (!this.pref) {
      return;
    }
    await this.pref.delete(key);
    await this.pref.flush();
  }

  // 关系型缓存：写入/读取视频摘要，供弱网时兜底展示
  async cacheVideo(id: string, title: string, coverUrl: string, playUrl: string): Promise<void> {
    if (!this.rdb) {
      return;
    }
    const value: relationalStore.ValuesBucket = {
      'id': id,
      'title': title,
      'cover_url': coverUrl,
      'play_url': playUrl,
      'created_at': Date.now()
    };
    await this.rdb.insert('cached_video', value);
  }

  async queryCachedVideos(): Promise<relationalStore.ValuesBucket[]> {
    if (!this.rdb) {
      return [];
    }
    const resultSet = await this.rdb.query('cached_video', ['id', 'title', 'cover_url', 'play_url']);
    const rows: relationalStore.ValuesBucket[] = [];
    while (resultSet.goToNextRow()) {
      rows.push({
        'id': resultSet.getString(resultSet.getColumnIndex('id')),
        'title': resultSet.getString(resultSet.getColumnIndex('title')),
        'cover_url': resultSet.getString(resultSet.getColumnIndex('cover_url')),
        'play_url': resultSet.getString(resultSet.getColumnIndex('play_url'))
      });
    }
    resultSet.close();
    return rows;
  }

  release(): void {
    this.pref = null;
    this.rdb?.close();
    this.rdb = null;
  }
}

// 单例导出，方便 Ability 与各 ViewModel 共享
export const StorageUtil: StorageUtilImpl = new StorageUtilImpl();
export default StorageUtil;
