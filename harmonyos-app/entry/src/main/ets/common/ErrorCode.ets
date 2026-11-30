// 统一业务错误码
export enum ErrorCode {
  SUCCESS = 0,
  NETWORK_ERROR = 1001,
  HTTP_ERROR = 1002,
  PARSE_ERROR = 1003,
  AUTH_EXPIRED = 1004,
  PERMISSION_DENIED = 1005,
  UPLOAD_FAILED = 1006,
  STORAGE_ERROR = 1007,
  UNKNOWN = 9999
}

const ERROR_MESSAGES: Map<number, string> = new Map<number, string>([
  [ErrorCode.SUCCESS, '成功'],
  [ErrorCode.NETWORK_ERROR, '网络连接异常，请检查网络'],
  [ErrorCode.HTTP_ERROR, '服务请求失败，请稍后重试'],
  [ErrorCode.PARSE_ERROR, '数据解析失败'],
  [ErrorCode.AUTH_EXPIRED, '登录已过期，请重新登录'],
  [ErrorCode.PERMISSION_DENIED, '权限不足'],
  [ErrorCode.UPLOAD_FAILED, '上传失败，请重试'],
  [ErrorCode.STORAGE_ERROR, '本地存储异常'],
  [ErrorCode.UNKNOWN, '未知错误']
]);

export function errorMessage(code: number): string {
  return ERROR_MESSAGES.get(code) ?? ERROR_MESSAGES.get(ErrorCode.UNKNOWN) as string;
}
