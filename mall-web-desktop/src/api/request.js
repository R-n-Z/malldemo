import axios from 'axios'
import { getToken, removeToken } from '@/utils/auth'
import { Message } from 'element-ui'

const request = axios.create({
  baseURL: 'http://localhost:8085',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  const res = response.data
  if (res.code === 401) {
    removeToken()
    window.location.href = '/login'
    return Promise.reject(new Error('登录已过期'))
  }
  if (res.code !== 200 && res.code !== undefined) {
    Message.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'Error'))
  }
  return res
}, error => {
  Message.error('网络错误，请稍后重试')
  return Promise.reject(error)
})

export default request
