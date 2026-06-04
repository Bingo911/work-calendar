/**
 * 月历日期
 */
export interface CalendarDay {
  date: string // 日期，格式 yyyy-MM-dd
  dayOfMonth: number // 几号
  dayOfWeek: string // 星期几，如"周一"
  workday: boolean // 是否工作日
  holidayName: string | null // 节假日名称，多个以逗号分隔；非节假日为 null
}
