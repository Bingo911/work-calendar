import http from '@/utils/http'
import type { ParseRequest, ParseResponse } from '@/types/holiday'

export const holidayApi = {
  /**
   * 解析假期通知 URL
   */
  parseHoliday(data: ParseRequest): Promise<ParseResponse> {
    return http.post('/api/holiday/parse', data)
  }
}
