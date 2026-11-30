import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, InternalAxiosRequestConfig } from '@ohos/axios';
import { Constants } from '../common/Constants';
import { Result } from '../common/Result';
import { ErrorCode } from '../common/ErrorCode';
import AuthUtil from '../utils/AuthUtil';

// axios 统一封装：注入 token、超时、错误码归一化
class HttpClient {
  private instance: AxiosInstance;

  constructor() {
    const config: AxiosRequestConfig = {
      baseURL: Constants.BASE_URL,
      timeout: Constants.REQUEST_TIMEOUT_MS,
      headers: { 'Content-Type': 'application/json' }
    };
    this.instance = axios.create(config);

    this.instance.interceptors.request.use(
      (requestConfig: InternalAxiosRequestConfig) => {
        const token = AuthUtil.getToken();
        if (token.length > 0) {
          requestConfig.headers.set('Authorization', `Bearer ${token}`);
        }
        return requestConfig;
      },
      (error: Error) => Promise.reject(error)
    );

    this.instance.interceptors.response.use(
      (response: AxiosResponse) => {
        const body = response.data as Result<Object>;
        if (body && body.code === ErrorCode.AUTH_EXPIRED) {
          AuthUtil.logout();
        }
        return response;
      },
      (error: Error) => Promise.reject(error)
    );
  }

  async get<T>(url: string, params?: Record<string, Object>): Promise<Result<T>> {
    try {
      const response: AxiosResponse<Result<T>> = await this.instance.get<Result<T>>(url, { params: params });
      return response.data;
    } catch (error) {
      return this.handleError<T>(error as Error);
    }
  }

  async post<T>(url: string, data?: Object): Promise<Result<T>> {
    try {
      const response: AxiosResponse<Result<T>> = await this.instance.post<Result<T>>(url, data);
      return response.data;
    } catch (error) {
      return this.handleError<T>(error as Error);
    }
  }

  async upload<T>(url: string, filePath: string): Promise<Result<T>> {
    try {
      const formData = new FormData();
      formData.append('file', filePath);
      const response: AxiosResponse<Result<T>> = await this.instance.post<Result<T>>(url, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      return response.data;
    } catch (error) {
      return this.handleError<T>(error as Error);
    }
  }

  private handleError<T>(error: Error): Result<T> {
    const message = error && error.message ? error.message : '网络请求失败';
    return Result.fail<T>(ErrorCode.NETWORK_ERROR, message);
  }
}

export default new HttpClient();
