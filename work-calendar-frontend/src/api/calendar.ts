import http from '@/utils/http'
import type { CalendarDay } from '@/types/calendar'

export const calendarApi = {
  /**
   * 查询指定年月的日历
   */
  getCalendar(year: number, month: number): Promise<CalendarDay[]> {
    return http.get(`/api/calendar/${year}/${month}`)
  }
}
