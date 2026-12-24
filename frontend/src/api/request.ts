// ============================================================================
// 统一请求层 request.ts —— 基于 axios 的 HTTP 客户端
// ----------------------------------------------------------------------------
// 实际项目里，接口请求通常集中封装，好处：
//   1. 统一 baseURL / 超时 / 请求头；
//   2. 统一携带 token、统一处理错误；
//   3. 业务代码只关心「调哪个接口、拿什么数据」。
//
// 注意：SSE「流式对话」不走这里（axios 不擅长读响应流），仍用 fetch，见 api/assistant.ts。
// ============================================================================
import axios from 'axios'
import type { AxiosRequestConfig, InternalAxiosRequestConfig } from 'axios'

// 创建实例：baseURL 取自环境变量（.env.* 里的 VITE_API_BASE）
const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器：发请求前统一处理（如附加登录 token）
service.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  // 演示：从 localStorage 取 token 并带上（本项目暂无登录，仅作示例）
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一剥壳与错误处理
service.interceptors.response.use(
  // 成功：直接返回 data（业务层就不用每次 .data）
  (response) => response.data,
  // 失败：把各种错误归一成可读信息，并弹提示
  (error) => {
    const status = error.response?.status
    const message: string = error.response?.data?.message || error.message || '请求失败，请稍后重试'
    // 统一提示（ElMessage 由 unplugin-auto-import 自动引入，无需手写 import）
    ElMessage.error(message)
    return Promise.reject(Object.assign(new Error(message), { status }))
  }
)

/**
 * 通用请求方法：带泛型 T，指定返回数据类型。
 * 例：request<{ id: number }>({ url: '/x', method: 'GET' })
 */
export function request<T = unknown>(config: AxiosRequestConfig): Promise<T> {
  // 响应拦截器已返回 data，所以这里断言成 T（运行时就是业务数据本身）
  return service.request(config) as unknown as Promise<T>
}

// 常用方法糖：get / post / delete
export const http = {
  get<T = unknown>(url: string, config?: AxiosRequestConfig) {
    return request<T>({ ...config, method: 'GET', url })
  },
  post<T = unknown>(url: string, data?: unknown, config?: AxiosRequestConfig) {
    return request<T>({ ...config, method: 'POST', url, data })
  },
  delete<T = unknown>(url: string, config?: AxiosRequestConfig) {
    return request<T>({ ...config, method: 'DELETE', url })
  }
}

export default service
