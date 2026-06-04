import { ref } from 'vue'
import { holidayDayApi } from '@/api/holiday-day'
import type { HolidayDay } from '@/types/holiday-day'
import { ElMessage } from 'element-plus'

// 统一成功提示：3s 自动关闭
function successMsg(msg: string) {
  ElMessage({ type: 'success', message: msg, duration: 3000 })
}

export function useHolidayDay() {
  const loading = ref(false)
  const list = ref<HolidayDay[]>([])
  const selectedIds = ref<number[]>([])

  const fetchList = async () => {
    loading.value = true
    try {
      list.value = await holidayDayApi.getAll()
    } catch {
      // 错误已由 http 拦截器处理
    } finally {
      loading.value = false
    }
  }

  const filterByYear = async (year: number) => {
    loading.value = true
    try {
      list.value = await holidayDayApi.getByYear(year)
    } catch {
      // 错误已由 http 拦截器处理
    } finally {
      loading.value = false
    }
  }

  const filterByDateRange = async (startDate: string, endDate: string) => {
    loading.value = true
    try {
      list.value = await holidayDayApi.getByDateRange(startDate, endDate)
    } catch {
      // 错误已由 http 拦截器处理
    } finally {
      loading.value = false
    }
  }

  const create = async (data: Omit<HolidayDay, 'id' | 'gmtCreate' | 'gmtModified'>) => {
    const id = await holidayDayApi.create(data)
    successMsg('创建成功')
    await fetchList()
    return id
  }

  const update = async (data: HolidayDay) => {
    await holidayDayApi.update(data)
    successMsg('更新成功')
    await fetchList()
  }

  const deleteById = async (id: number) => {
    await holidayDayApi.deleteById(id)
    successMsg('删除成功')
    await fetchList()
  }

  const batchDelete = async (ids: number[]) => {
    await holidayDayApi.batchDelete(ids)
    successMsg('批量删除成功')
    selectedIds.value = []
    await fetchList()
  }

  const deleteByYear = async (year: number) => {
    const count = await holidayDayApi.deleteByYear(year)
    successMsg(`已删除 ${year} 年的 ${count} 条数据`)
    await fetchList()
  }

  const downloadTemplate = async () => {
    const blob = await holidayDayApi.downloadTemplate()
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '节假日导入模板.xlsx'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }

  const importFile = async (file: File) => {
    const result = await holidayDayApi.importFile(file)
    if (result.successCount > 0) {
      successMsg(`导入成功：${result.successCount} 条记录`)
    }
    await fetchList()
    return result
  }

  return {
    loading,
    list,
    selectedIds,
    fetchList,
    filterByYear,
    filterByDateRange,
    create,
    update,
    deleteById,
    batchDelete,
    deleteByYear,
    downloadTemplate,
    importFile
  }
}
