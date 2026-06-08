import request from './request'

export function createSession(data) {
  return request.post('/chat/session/create', data)
}

export function sendMessage(sessionId, content) {
  return request.post('/chat/send', { sessionId, content })
}

export function getMessages(sessionId) {
  return request.get(`/chat/messages/${sessionId}`)
}
