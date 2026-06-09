import Stomp from 'stompjs'
import SockJS from 'sockjs-client'
import { getToken } from '@/utils/auth'

// 生产环境通过构建时注入 API_URL，dev 用 localhost
var PORTAL_HOST = (typeof process !== 'undefined' && process.env && process.env.API_URL)
  ? process.env.API_URL.replace(/\/$/, '')
  : 'http://localhost:8085'
var WS_URL = PORTAL_HOST + '/ws'

var stompClient = null
var connected = false

export function getClient() {
  if (stompClient && connected) return Promise.resolve(stompClient)

  return new Promise(function (resolve, reject) {
    var sock = new SockJS(WS_URL)
    stompClient = Stomp.over(sock)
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

export function disconnect() {
  if (stompClient && connected) {
    stompClient.disconnect()
    stompClient = null
    connected = false
  }
}
