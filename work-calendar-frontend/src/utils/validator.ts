import type { FormRules } from 'element-plus'

/**
 * 验证 URL 格式
 */
export function validateUrl(url: string): boolean {
  try {
    const parsed = new URL(url)
    return parsed.protocol === 'http:' || parsed.protocol === 'https:'
  } catch {
    return false
  }
}

/**
 * 验证年份范围（2000-2100）
 */
export function validateYear(year: number): boolean {
  return Number.isInteger(year) && year >= 2000 && year <= 2100
}

/**
 * 返回 Element Plus 表单验证规则对象
 */
export function createFormRules(): FormRules {
  return {
    year: [
      { required: true, message: '请输入年份', trigger: 'blur' },
      {
        validator: (_rule, value, callback) => {
          if (!validateYear(Number(value))) {
            callback(new Error('年份范围：2000-2100'))
          } else {
            callback()
          }
        },
        trigger: 'blur'
      }
    ],
    holidayName: [
      { required: true, message: '请输入节日名称', trigger: 'blur' }
    ],
    holidayDate: [
      { required: true, message: '请选择日期', trigger: 'change' },
      {
        pattern: /^\d{4}-\d{2}-\d{2}$/,
        message: '日期格式：yyyy-MM-dd',
        trigger: 'blur'
      }
    ],
    isOffDay: [
      { required: true, message: '请选择是否休息日', trigger: 'change' }
    ]
  }
}
