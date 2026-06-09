import axios from 'axios'
import { getToken, removeToken } from '@/utils/auth'
import { Message } from 'element-ui'

var request = axios.create({
  baseURL: process.env.VUE_APP_API_URL || 'http://localhost:8085',
  timeout: 15000
})

request.interceptors.request.use(function(config) {
  var token = getToken()
  if (token) {
    config.headers['Authorization'] = 'Bearer ' + token
  }
  return config
}, function(error) {
  return Promise.reject(error)
})

request.interceptors.response.use(function(response) {
  var res = response.data
  if (res.code === 401) {
    removeToken()
    Message.warning('登录已过期，请重新登录')
    setTimeout(function() {
      window.location.href = '/login'
    }, 800)
    return Promise.reject(new Error('登录已过期'))
  }
  if (res.code !== 200 && res.code !== undefined) {
    Message.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'Error'))
  }
  return res
}, function(error) {
  // HTTP 401/403 未登录时不弹错误提示，静默处理
  if (error.response && (error.response.status === 401 || error.response.status === 403)) {
    return Promise.reject(error)
  }
  // 网络错误时静默处理，不弹 toast（避免页面刷新时大量弹窗）
  return Promise.reject(error)
})

export default request
