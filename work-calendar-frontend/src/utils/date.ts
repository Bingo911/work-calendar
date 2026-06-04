import dayjs from 'dayjs'

/**
 * 格式化日期为 yyyy-MM-dd
 */
export function formatDate(date: Date | string): string {
  return dayjs(date).format('YYYY-MM-DD')
}

/**
 * 验证日期字符串格式为 yyyy-MM-dd 且日期合法
 */
export function isValidDate(dateStr: string): boolean {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(dateStr)) {
    return false
  }
  return dayjs(dateStr, 'YYYY-MM-DD', true).isValid()
}

/**
 * 获取当前年份
 */
export function getCurrentYear(): number {
  return dayjs().year()
}

/**
 * 获取当前月份（1-12）
 */
export function getCurrentMonth(): number {
  return dayjs().month() + 1
}

/**
 * 格式化为 yyyyMMdd_HHmmss（用于文件名时间戳）
 */
export function formatDateTime(date: Date | string): string {
  return dayjs(date).format('YYYYMMDD_HHmmss')
}
