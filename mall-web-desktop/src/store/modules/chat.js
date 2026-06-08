export default {
  namespaced: true,
  state: {
    sessionId: null,
    messages: [],
    unreadCount: 0
  },
  mutations: {
    SET_SESSION(state, id) { state.sessionId = id },
    SET_MESSAGES(state, msgs) { state.messages = msgs },
    ADD_MESSAGE(state, msg) { state.messages.push(msg) }
  }
}
