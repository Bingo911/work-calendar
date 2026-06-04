import http from '@/utils/http'
import type { HolidayDay, ImportResult } from '@/types/holiday-day'

export const holidayDayApi = {
  getById(id: number): Promise<HolidayDay> {
    return http.get(`/api/holiday-day/${id}`)
  },

  getByYear(year: number): Promise<HolidayDay[]> {
    return http.get(`/api/holiday-day/year/${year}`)
  },

  getByDateRange(startDate: string, endDate: string): Promise<HolidayDay[]> {
    return http.get('/api/holiday-day/range', { params: { startDate, endDate } })
  },

  getAll(): Promise<HolidayDay[]> {
    return http.get('/api/holiday-day/list')
  },

  create(data: Omit<HolidayDay, 'id' | 'gmtCreate' | 'gmtModified'>): Promise<number> {
    return http.post('/api/holiday-day', data)
  },

  update(data: HolidayDay): Promise<boolean> {
    return http.put('/api/holiday-day', data)
  },

  deleteById(id: number): Promise<boolean> {
    return http.delete(`/api/holiday-day/${id}`)
  },

  batchDelete(ids: number[]): Promise<boolean> {
    return http.delete('/api/holiday-day/batch', { data: ids })
  },

  deleteByYear(year: number): Promise<number> {
    return http.delete(`/api/holiday-day/year/${year}`)
  },

  downloadTemplate(): Promise<Blob> {
    return http.get('/api/holiday-day/template', { responseType: 'blob' })
  },

  importFile(file: File): Promise<ImportResult> {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/api/holiday-day/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
