// 时间格式化工具
export class DateUtil {
  // 时间戳 -> yyyy-MM-dd HH:mm
  static formatTime(timestamp: number): string {
    const date = new Date(timestamp);
    const year = date.getFullYear();
    const month = DateUtil.pad(date.getMonth() + 1);
    const day = DateUtil.pad(date.getDate());
    const hour = DateUtil.pad(date.getHours());
    const minute = DateUtil.pad(date.getMinutes());
    return `${year}-${month}-${day} ${hour}:${minute}`;
  }

  // 相对时间：刚刚 / x分钟前 / x小时前 / x天前 / 具体日期
  static relativeTime(timestamp: number): string {
    const diff = Date.now() - timestamp;
    if (diff < 60 * 1000) {
      return '刚刚';
    }
    if (diff < 60 * 60 * 1000) {
      return `${Math.floor(diff / (60 * 1000))}分钟前`;
    }
    if (diff < 24 * 60 * 60 * 1000) {
      return `${Math.floor(diff / (60 * 60 * 1000))}小时前`;
    }
    if (diff < 7 * 24 * 60 * 60 * 1000) {
      return `${Math.floor(diff / (24 * 60 * 60 * 1000))}天前`;
    }
    return DateUtil.formatTime(timestamp).slice(0, 10);
  }

  // 视频时长：秒 -> mm:ss
  static formatDuration(seconds: number): string {
    const total = Math.max(0, Math.floor(seconds));
    const minute = Math.floor(total / 60);
    const second = total % 60;
    return `${DateUtil.pad(minute)}:${DateUtil.pad(second)}`;
  }

  // 大数缩写：10000 -> 1.0万
  static formatCount(count: number): string {
    if (count < 10000) {
      return `${count}`;
    }
    return `${(count / 10000).toFixed(1)}万`;
  }

  static todayStart(): number {
    const date = new Date();
    date.setHours(0, 0, 0, 0);
    return date.getTime();
  }

  private static pad(value: number): string {
    return value < 10 ? `0${value}` : `${value}`;
  }
}
