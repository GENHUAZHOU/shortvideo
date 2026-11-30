import http from './HttpClient';
import { Constants } from '../common/Constants';
import { Result } from '../common/Result';
import { LoginResult } from '../models/User';

// 认证接口：短信验证码登录 / 退出
class AuthApi {
  sendSmsCode(phone: string): Promise<Result<boolean>> {
    return http.post<boolean>(Constants.PATH_LOGIN_SMS, { 'phone': phone });
  }

  loginBySms(phone: string, code: string): Promise<Result<LoginResult>> {
    return http.post<LoginResult>(Constants.PATH_LOGIN, {
      'type': 'sms',
      'phone': phone,
      'code': code
    });
  }

  loginByThirdParty(provider: string, openId: string): Promise<Result<LoginResult>> {
    return http.post<LoginResult>(Constants.PATH_LOGIN, {
      'type': provider,
      'openId': openId
    });
  }

  refreshToken(refreshToken: string): Promise<Result<LoginResult>> {
    return http.post<LoginResult>('/auth/refresh', { 'refreshToken': refreshToken });
  }

  logout(): Promise<Result<boolean>> {
    return http.post<boolean>('/auth/logout');
  }
}

export default new AuthApi();
