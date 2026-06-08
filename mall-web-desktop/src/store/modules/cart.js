import request from '@/api/request'

export default {
  namespaced: true,
  state: {
    items: [],
    totalCount: 0,
    totalPrice: 0
  },
  mutations: {
    SET_ITEMS(state, items) {
      state.items = items
      state.totalCount = items.reduce((s, i) => s + (i.quantity || 1), 0)
      state.totalPrice = items.reduce((s, i) => s + (i.price || 0) * (i.quantity || 1), 0)
    }
  },
  actions: {
    async fetchCart({ commit }) {
      try {
        const res = await request.get('/cart/list')
        commit('SET_ITEMS', res.data || [])
      } catch (e) {
        commit('SET_ITEMS', [])
      }
    },
    async addItem({ dispatch }, { productId, skuId, quantity }) {
      await request.post('/cart/add', { productId, skuId, quantity })
      await dispatch('fetchCart')
    },
    async removeItem({ dispatch }, cartItemId) {
      await request.post('/cart/delete', { cartItemId })
      await dispatch('fetchCart')
    },
    async updateQuantity({ dispatch }, { cartItemId, quantity }) {
      await request.get('/cart/update/quantity', { params: { id: cartItemId, quantity } })
      await dispatch('fetchCart')
    }
  }
}
