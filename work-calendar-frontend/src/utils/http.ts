import axios from 'axios'
import type { AxiosInstance, AxiosError, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

const http: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器：添加 Authorization header
http.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 从环境变量或 localStorage 获取 token
    const token = import.meta.env.VITE_API_TOKEN || localStorage.getItem('api_token') || '46676202-990c-498b-b2ae-2483dd25fdf1'
    if (token) {
      config.headers.Authorization = token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
http.interceptors.response.use(
  (response: AxiosResponse) => response.data,
  (error: AxiosError) => {
    let message = '请求失败，请稍后重试'

    if (error.response) {
      const { status, data } = error.response
      if (status >= 400 && status < 500) {
        // 4xx：参数错误或资源不存在
        message = (data as any)?.message || `请求参数错误（${status}）`
      } else if (status >= 500) {
        // 5xx：服务器错误
        message = `服务器错误，请稍后重试（${status}）`
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时，请检查网络连接后重试'
    } else if (error.request) {
      message = '网络连接失败，请检查网络是否正常'
    }

    // 记录详细错误到控制台供开发调试
    console.error('[HTTP Error]', {
      url: error.config?.url,
      method: error.config?.method,
      status: error.response?.status,
      data: error.response?.data,
      message: error.message
    })

    // 错误提示：持续显示，需用户手动关闭（duration: 0）
    ElMessage({
      type: 'error',
      message,
      duration: 5000,
      showClose: true
    })

    return Promise.reject(new Error(message))
  }
)

export default http
