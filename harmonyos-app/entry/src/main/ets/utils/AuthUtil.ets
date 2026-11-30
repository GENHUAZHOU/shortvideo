import common from '@ohos.app.ability.common';
import StorageUtil from './StorageUtil';
import { Constants } from '../common/Constants';
import { User, UserItem } from '../models/User';

// 登录态管理：token 与用户资料的本地持久化
class AuthUtilImpl {
  private token: string = '';
  private currentUser: User | null = null;

  init(context: common.Context): void {
    StorageUtil.init(context);
    this.token = StorageUtil.getStringSync(Constants.TOKEN_KEY, '');
    const raw = StorageUtil.getStringSync(Constants.USER_KEY, '');
    if (raw.length > 0) {
      try {
        this.currentUser = JSON.parse(raw) as User;
      } catch (error) {
        console.error(`[AuthUtil] parse user failed: ${JSON.stringify(error)}`);
      }
    }
  }

  getToken(): string {
    return this.token;
  }

  getUser(): User | null {
    return this.currentUser;
  }

  isLoggedIn(): boolean {
    return this.token.length > 0;
  }

  async saveLogin(token: string, user: User): Promise<void> {
    this.token = token;
    this.currentUser = user;
    await StorageUtil.setString(Constants.TOKEN_KEY, token);
    await StorageUtil.setString(Constants.USER_KEY, JSON.stringify(user));
  }

  async updateUser(user: User): Promise<void> {
    this.currentUser = user;
    await StorageUtil.setString(Constants.USER_KEY, JSON.stringify(user));
  }

  async logout(): Promise<void> {
    this.token = '';
    this.currentUser = null;
    await StorageUtil.remove(Constants.TOKEN_KEY);
    await StorageUtil.remove(Constants.USER_KEY);
  }

  // 未登录时的游客身份，供页面占位展示
  guestUser(): User {
    const guest = new UserItem();
    guest.nickname = '游客';
    return guest;
  }
}

export const AuthUtil: AuthUtilImpl = new AuthUtilImpl();
export default AuthUtil;
