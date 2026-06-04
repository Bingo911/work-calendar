import * as XLSX from 'xlsx'
import { formatDateTime } from './date'

/**
 * 触发浏览器下载 Blob 文件
 */
export function downloadBlob(blob: Blob, filename: string): void {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

/**
 * 将数组数据导出为 Excel 并触发下载
 * @param data 数据行数组（对象数组）
 * @param headers 列标题映射 { 字段名: 列标题 }
 * @param filenamePrefix 文件名前缀，如"节假日明细"
 */
export function exportToExcel<T extends Record<string, unknown>>(
  data: T[],
  headers: Record<keyof T, string>,
  filenamePrefix: string
): void {
  // 转换数据为二维数组（带表头）
  const headerKeys = Object.keys(headers) as (keyof T)[]
  const headerRow = headerKeys.map(key => headers[key])

  const dataRows = data.map(item =>
    headerKeys.map(key => item[key])
  )

  const sheetData = [headerRow, ...dataRows]

  const ws = XLSX.utils.aoa_to_sheet(sheetData)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Sheet1')

  const timestamp = formatDateTime(new Date())
  const filename = `${filenamePrefix}_${timestamp}.xlsx`

  XLSX.writeFile(wb, filename)
}
