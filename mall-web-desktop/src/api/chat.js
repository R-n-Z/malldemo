import request from './request'

export function createChatSession(data) {
  return request.post('/chat/session/create', data)
}

export function getChatMessages(sessionId) {
  return request.get('/chat/messages/' + sessionId)
}

export function sendChatMessage(data) {
  return request.post('/chat/send', data)
}

export function closeChatSession(sessionId) {
  return request.post('/chat/session/close/' + sessionId)
}

export function recallChatMessage(messageId) {
  return request.post('/chat/recall/' + messageId)
}
