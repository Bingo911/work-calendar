/**
 * 节假日明细
 */
export interface HolidayDay {
  id?: number // 主键ID（新增时可选）
  year: number // 年份
  holidayName: string // 节日名称
  holidayDate: string // 日期(yyyy-MM-dd)
  isOffDay: boolean // 是否休息日（true=休息日，false=补班）
  sourceUrl?: string // 来源URL（可选）
  gmtCreate?: string // 创建时间（只读）
  gmtModified?: string // 修改时间（只读）
}

/**
 * 导入结果
 */
export interface ImportResult {
  successCount: number // 成功导入的记录数
  failCount: number // 失败的记录数
  errors: string[] // 错误信息列表，包含行号和错误原因
}
