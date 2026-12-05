import { ErrorCode } from './ErrorCode';

// 统一接口返回包装
export class Result<T> {
  code: number;
  message: string;
  data: T | null;

  constructor(code: number, message: string, data: T | null) {
    this.code = code;
    this.message = message;
    this.data = data;
  }

  isSuccess(): boolean {
    return this.code === ErrorCode.SUCCESS;
  }

  static ok<T>(data: T): Result<T> {
    return new Result<T>(ErrorCode.SUCCESS, 'success', data);
  }

  static fail<T>(code: number, message: string): Result<T> {
    return new Result<T>(code, message, null);
  }
}

// 分页返回包装
export class PageResult<T> {
  list: T[];
  cursor: string;
  hasMore: boolean;

  constructor(list: T[], cursor: string, hasMore: boolean) {
    this.list = list;
    this.cursor = cursor;
    this.hasMore = hasMore;
  }

  static empty<T>(): PageResult<T> {
    return new PageResult<T>([], '', false);
  }
}

// 信息流分页返回包装（对应后端 FeedPage）
export class FeedPage<T> {
  list: T[];
  page: number;
  hasMore: boolean;

  constructor(list: T[], page: number, hasMore: boolean) {
    this.list = list;
    this.page = page;
    this.hasMore = hasMore;
  }

  static empty<T>(): FeedPage<T> {
    return new FeedPage<T>([], 1, false);
  }
}
