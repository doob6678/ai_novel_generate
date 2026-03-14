import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { message } from 'ant-design-vue'

// 创建axios实例
const request: AxiosInstance = axios.create({
  baseURL: 'http://localhost:8081/api',
  timeout: 10000,
  withCredentials: true, // 携带cookie
  headers: {
    'Content-Type': 'application/json;charset=UTF-8',
    'Cache-Control': 'no-cache, no-store, must-revalidate',
    'Pragma': 'no-cache',
    'Expires': '0'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config: AxiosRequestConfig) => {
    // 获取Sa-Token信息
    const tokenName = localStorage.getItem('tokenName')
    const tokenValue = localStorage.getItem('tokenValue')
    
    // 确保headers存在
    if (!config.headers) {
      config.headers = {}
    }
    
    // 如果存在token信息，则动态设置到请求头
    if (tokenName && tokenValue) {
      config.headers[tokenName] = tokenValue
    }
    
    // 为每个请求添加禁用缓存的头信息
    config.headers['Cache-Control'] = 'no-cache, no-store, must-revalidate'
    config.headers['Pragma'] = 'no-cache'
    config.headers['Expires'] = '0'
    
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    const { data } = response
    
    // 检查HTTP状态码
    if (response.status === 200) {
      // 如果是blob类型的响应（文件下载），直接返回data
      if (response.config.responseType === 'blob') {
        return data
      }
      
      // 检查业务状态码，成功是0
      if (data.code === 0) {
        return data
      } else {
        // 业务失败，显示后端返回的错误信息
        message.error(data.message || '操作失败')
        return Promise.reject(new Error(data.message || '操作失败'))
      }
    }
    
    // HTTP状态码不是200
    return Promise.reject(new Error(data.message || '请求失败'))
  },
  (error) => {
    console.error('响应错误:', error)
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          message.error('未授权，请重新登录')
          // 清除Sa-Token相关信息
          localStorage.removeItem('tokenName')
          localStorage.removeItem('tokenValue')
          localStorage.removeItem('userId')
          // 跳转到登录页
          window.location.href = '/login'
          break
        case 403:
          message.error('拒绝访问')
          break
        case 404:
          message.error('请求地址出错')
          break
        case 500:
          message.error('服务器内部错误')
          break
        default:
          message.error(data?.message || '请求失败')
      }
    } else if (error.request) {
      message.error('网络错误，请检查网络连接')
    } else {
      message.error('请求配置错误')
    }
    
    return Promise.reject(error)
  }
)

export default request