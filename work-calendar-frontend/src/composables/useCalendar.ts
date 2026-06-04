import { ref } from 'vue'
import { calendarApi } from '@/api/calendar'
import type { CalendarDay } from '@/types/calendar'
import { ElMessage } from 'element-plus'

export function useCalendar() {
  const loading = ref(false)
  const calendarData = ref<CalendarDay[]>([])
  const currentYear = ref(new Date().getFullYear())
  const currentMonth = ref(new Date().getMonth() + 1)

  const fetchCalendar = async (year: number, month: number) => {
    loading.value = true
    try {
      calendarData.value = await calendarApi.getCalendar(year, month)
      currentYear.value = year
      currentMonth.value = month
    } catch (error: any) {
      ElMessage.error(error.message || '获取月历数据失败')
    } finally {
      loading.value = false
    }
  }

  const goToPreviousMonth = () => {
    if (currentMonth.value === 1) {
      fetchCalendar(currentYear.value - 1, 12)
    } else {
      fetchCalendar(currentYear.value, currentMonth.value - 1)
    }
  }

  const goToNextMonth = () => {
    if (currentMonth.value === 12) {
      fetchCalendar(currentYear.value + 1, 1)
    } else {
      fetchCalendar(currentYear.value, currentMonth.value + 1)
    }
  }

  const goToCurrentMonth = () => {
    const now = new Date()
    fetchCalendar(now.getFullYear(), now.getMonth() + 1)
  }

  return {
    loading,
    calendarData,
    currentYear,
    currentMonth,
    fetchCalendar,
    goToPreviousMonth,
    goToNextMonth,
    goToCurrentMonth
  }
}
