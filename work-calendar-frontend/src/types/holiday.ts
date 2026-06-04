/**
 * 解析请求
 */
export interface ParseRequest {
  url: string // 假期通知网址
  year: number // 年份
}

/**
 * 假期明细结果
 */
export interface DayResult {
  holidayName: string // 节日名称
  holidayDate: string // 日期(yyyy-MM-dd)
  isOffDay: boolean // 是否休息日（false表示补班）
}

/**
 * 解析响应
 */
export interface ParseResponse {
  status: 'SUCCESS' | 'FAILED' // 解析状态
  message: string // 消息
  dayCount: number // 解析到的假期数量
  days: DayResult[] // 假期明细列表
}
