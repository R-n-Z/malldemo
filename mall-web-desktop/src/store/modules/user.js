import { getToken, setToken, removeToken } from '@/utils/auth'
import request from '@/api/request'

export default {
  namespaced: true,
  state: {
    token: getToken() || '',
    userInfo: {}
  },
  mutations: {
    SET_TOKEN(state, token) { state.token = token },
    SET_USER(state, info) { state.userInfo = info },
    CLEAR(state) { state.token = ''; state.userInfo = {} }
  },
  actions: {
    async login({ commit }, { username, password }) {
      const res = await request.post('/sso/login', { username, password })
      const token = res.data.token
      setToken(token)
      commit('SET_TOKEN', token)
      return token
    },
    async register({ commit }, data) {
      return await request.post('/sso/register', data)
    },
    async getUserInfo({ commit }) {
      const res = await request.get('/member/info')
      commit('SET_USER', res.data)
      return res.data
    },
    logout({ commit }) {
      removeToken()
      commit('CLEAR')
    }
  }
}
