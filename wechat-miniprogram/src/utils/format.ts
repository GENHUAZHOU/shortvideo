// 展示格式化工具

/** 大数字缩写：10000 -> 1.1w */
export function formatCount(value = 0): string {
  if (value < 10000) return String(value)
  if (value < 100000000) return `${(value / 10000).toFixed(1).replace(/\.0$/, '')}w`
  return `${(value / 100000000).toFixed(1).replace(/\.0$/, '')}亿`
}

/** 秒 -> mm:ss */
export function formatDuration(seconds = 0): string {
  const total = Math.max(0, Math.floor(seconds))
  const m = Math.floor(total / 60)
  const s = total % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

/** 相对时间：刚刚 / x分钟前 / x小时前 / x天前 / 日期 */
export function formatRelativeTime(iso: string): string {
  const time = new Date(iso.replace(/-/g, '/')).getTime()
  if (Number.isNaN(time)) return iso
  const diff = Date.now() - time
  if (diff < 60 * 1000) return '刚刚'
  if (diff < 60 * 60 * 1000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 24 * 60 * 60 * 1000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 7 * 24 * 60 * 60 * 1000) return `${Math.floor(diff / 86400000)}天前`
  return iso.slice(0, 10)
}

/** 日期：YYYY-MM-DD HH:mm */
export function formatDate(input: string | number | Date): string {
  const d = input instanceof Date ? input : new Date(input)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

/** 生成简易本地 ID（草稿用，正式数据由后端生成） */
export function createLocalId(): string {
  return `${Date.now()}_${Math.random().toString(36).slice(2, 8)}`
}
