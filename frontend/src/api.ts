import axios from 'axios'
import { ElMessage } from 'element-plus'

export interface PageResult<T> {
  total: number
  page: number
  size: number
  records: T[]
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

const request = axios.create({ baseURL: '/api', timeout: 10000 })

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use((response) => {
  const body = response.data as ApiResponse<unknown>
  if (body && body.code && body.code !== 200) {
    if (body.code === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.error(body.message || '登录已失效')
      if (window.location.pathname !== '/login') window.location.href = '/login'
    } else if (body.code === 403) {
      ElMessage.error(body.message || '无权限')
    }
    return Promise.reject(new Error(body.message || '请求失败'))
  }
  return response
})

export function apiGet<T>(url: string, params?: Record<string, unknown>) {
  return request.get<ApiResponse<T>>(url, { params }).then((res) => res.data.data)
}

export function apiPost<T>(url: string, data?: unknown) {
  return request.post<ApiResponse<T>>(url, data).then((res) => res.data.data)
}

export function apiPut<T>(url: string, data?: unknown) {
  return request.put<ApiResponse<T>>(url, data).then((res) => res.data.data)
}

export function apiDelete<T>(url: string) {
  return request.delete<ApiResponse<T>>(url).then((res) => res.data.data)
}

export function apiUpload<T>(url: string, formData: FormData) {
  return request.post<ApiResponse<T>>(url, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then((res) => res.data.data)
}

export function attachmentUrl(id: number) {
  return `/api/attachments/${id}`
}
