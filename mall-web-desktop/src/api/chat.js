import axios from 'axios'

const agentRequest = axios.create({
  baseURL: 'http://localhost:9900',
  timeout: 15000
})

export function createSession(data) {
  return agentRequest.post('/api/chat', {
    Id: `desktop_${Date.now()}`,
    Question: '你好',
    productName: 'MALL商城'
  }).then(res => ({ data: { id: (res.data && res.data.sessionId) || 'desktop_' + Date.now() } }))
}

export function sendMessage(sessionId, content) {
  return agentRequest.post('/api/chat', {
    Id: sessionId,
    Question: content
  })
}

export function getMessages(sessionId) {
  return agentRequest.get(`/api/chat/session/${sessionId}`)
}
