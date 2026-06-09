import Stomp from 'stompjs'
import SockJS from 'sockjs-client'
import { getToken } from '@/utils/auth'

var WS_URL = (process.env.VUE_APP_API_URL || 'http://localhost:8085').replace(/\/$/, '') + '/ws'

var stompClient = null
var connected = false

/**
 * 获取或创建 STOMP 连接（单例，自动重连）
 */
export function getClient() {
  if (stompClient && connected) return Promise.resolve(stompClient)

  return new Promise(function (resolve, reject) {
    var sock = new SockJS(WS_URL)
    stompClient = Stomp.over(sock)

    // 关闭调试日志
    stompClient.debug = null

    stompClient.connect(
      { token: getToken() || '' },
      function () {
        connected = true
        resolve(stompClient)
      },
      function (error) {
        console.warn('STOMP 连接失败', error)
        connected = false
        reject(error)
      }
    )
  })
}

/**
 * 订阅主题
 * @param {string} destination  例如 '/topic/chat/123'
 * @param {function} callback   收到消息时回调 (body)
 * @returns {Promise<{unsubscribe}>}
 */
export function subscribe(destination, callback) {
  return getClient().then(function (client) {
    var sub = client.subscribe(destination, function (msg) {
      try {
        var body = JSON.parse(msg.body)
        callback(body)
      } catch (e) {
        callback(msg.body)
      }
    })
    return { unsubscribe: function () { sub.unsubscribe() } }
  })
}

/**
 * 断开连接
 */
export function disconnect() {
  if (stompClient && connected) {
    stompClient.disconnect()
    stompClient = null
    connected = false
  }
}
